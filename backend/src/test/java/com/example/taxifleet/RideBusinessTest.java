package com.example.taxifleet;

import com.example.taxifleet.entity.AssignmentCandidate;
import com.example.taxifleet.repository.AssignmentCandidateRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration du cycle de vie des courses et de l'attribution.
 * Scénarios du cahier des charges (§15) :
 *  - permis expiré / chauffeur suspendu / véhicule en maintenance jamais proposés ;
 *  - pas de double attribution (chevauchement) ;
 *  - démarrage uniquement depuis ASSIGNEE ;
 *  - achèvement qui libère les ressources ; annulation motivée qui libère ;
 *  - dérogation journalisée ; USER limité à ses propres courses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class RideBusinessTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AssignmentCandidateRepository candidateRepository;

    // === Création ==========================================================

    @Test
    void creationCourseValideRenvoie201AvecReference() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);

        mockMvc.perform(post("/api/v1/rides")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rideJson(clientId, "2027-02-10T09:00:00", 2, null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference", containsString("C-")))
                .andExpect(jsonPath("$.status").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.client.id").value(clientId));
    }

    @Test
    void courseSansClientRenvoie400() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(post("/api/v1/rides")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientId": null, "departureAddress": "A", "destinationAddress": "B",
                                 "scheduledAt": "2027-02-10T09:00:00", "passengers": 1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.clientId").exists());
    }

    // === Candidats / éligibilité ===========================================

    @Test
    void candidatsExcluentPermisExpireSuspenduEtSansVehicule() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-02-12T09:00:00", 2, null);

        MvcResult result = mockMvc.perform(get("/api/v1/rides/" + rideId + "/candidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty())
                // Andry Rakoto : DISPONIBLE, permis valide, véhicule 1234 TB → éligible
                .andExpect(jsonPath("$[*].driver.licenseNumber", hasItem("B-123456")))
                // Permis expiré (31/01/2026) → jamais proposé
                .andExpect(jsonPath("$[*].driver.licenseNumber", not(hasItem("B-345678"))))
                // Chauffeur suspendu → jamais proposé
                .andExpect(jsonPath("$[*].driver.licenseNumber", not(hasItem("B-567890"))))
                // Chauffeur DISPONIBLE mais SANS véhicule associé → jamais proposé
                .andExpect(jsonPath("$[*].driver.licenseNumber", not(hasItem("B-789012"))))
                // Classement et score explicables
                .andExpect(jsonPath("$[0].rank").value(1))
                .andExpect(jsonPath("$[0].score").exists())
                .andExpect(jsonPath("$[0].explanation").exists())
                .andReturn();

        // Les véhicules proposés sont tous DISPONIBLE
        String body = result.getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(body.contains("MAINTENANCE"),
                "Un véhicule en maintenance ne doit jamais être proposé : " + body);
    }

    // === Attribution =======================================================

    @Test
    void attributionSuccesPuisDoubleAttributionInterdite() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-03-05T08:00:00", 2, null);
        long jeanId = driverIdByLicense(token, "B-123456");

        // Attribution vers Jean (motif fourni au cas où il ne serait pas premier)
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + jeanId
                                + ", \"overrideReason\": \"Choix validé par le dispatcher\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNEE"))
                .andExpect(jsonPath("$.driver.licenseNumber").value("B-123456"))
                .andExpect(jsonPath("$.assignedAt").exists());

        // Les candidats ne sont plus calculables (plus EN_ATTENTE)
        mockMvc.perform(get("/api/v1/rides/" + rideId + "/candidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_OPERATION"));

        // Deuxième attribution → refusée
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + jeanId + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_OPERATION"));
    }

    @Test
    void attributionVersChauffeurNonEligibleRenvoie400() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-03-06T08:00:00", 2, null);
        // Paul Andry : permis expiré → jamais éligible, même s'il est DISPONIBLE
        long paulId = driverIdByLicense(token, "B-345678");

        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + paulId + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));
    }

    @Test
    void derrogationSurSecondCandidatExigeMotifEtEstJournalisee() throws Exception {
        String token = login("manager", "manager123");
        long clientId = firstClientId(token);

        // S'assurer que le véhicule de Mialy (4567 AB) est disponible pour ce test
        long marieVehicleId = vehicleIdByPlate(token, "4567 AB");
        mockMvc.perform(patch("/api/v1/vehicles/" + marieVehicleId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DISPONIBLE\"}"))
                .andExpect(status().isOk());

        long rideId = createRide(token, clientId, "2026-12-15T10:00:00", 2, 10.0);
        List<String> licenses = candidateLicenses(token, rideId);
        assumeTrue(licenses.size() >= 2,
                "Ce test nécessite au moins deux candidats éligibles");

        String secondLicense = licenses.get(1);
        long secondDriverId = driverIdByLicense(token, secondLicense);

        // Sans motif → refusé
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + secondDriverId + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));

        // Avec motif → accepté
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + secondDriverId
                                + ", \"overrideReason\": \"Client fidèle qui demande ce chauffeur\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNEE"))
                .andExpect(jsonPath("$.driver.licenseNumber").value(secondLicense));

        // La dérogation est journalisée en base
        List<AssignmentCandidate> journal = candidateRepository
                .findByRideIdOrderByCandidateRankAsc(rideId);
        boolean overrideLogged = journal.stream().anyMatch(c ->
                c.isSelected() && c.isOverrideUsed()
                        && c.getOverrideReason() != null
                        && c.getCandidateRank() > 1);
        org.junit.jupiter.api.Assertions.assertTrue(overrideLogged,
                "La dérogation doit être journalisée avec son motif");
    }

    @Test
    void chauffeurDejaOccupeExcluParChevauchement() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long jeanId = driverIdByLicense(token, "B-123456");

        // Course A attribuée à Jean : 12/04/2027 10:00 (créneau ~10:00-11:00)
        long rideA = createRide(token, clientId, "2027-04-12T10:00:00", 2, null);
        mockMvc.perform(post("/api/v1/rides/" + rideA + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + jeanId
                                + ", \"overrideReason\": \"Seul candidat disponible\"}"))
                .andExpect(status().isOk());

        // Course B qui chevauche : Jean doit être exclu (il est DISPONIBLE mais occupé)
        long rideB = createRide(token, clientId, "2027-04-12T10:30:00", 2, null);
        mockMvc.perform(get("/api/v1/rides/" + rideB + "/candidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].driver.licenseNumber",
                        not(hasItem("B-123456"))));

        // Course C sans chevauchement : Jean redevient éligible
        long rideC = createRide(token, clientId, "2027-04-12T16:00:00", 2, null);
        mockMvc.perform(get("/api/v1/rides/" + rideC + "/candidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].driver.licenseNumber", hasItem("B-123456")));
    }

    @Test
    void attributionInterditeAuRoleUser() throws Exception {
        String userToken = login("user", "user123");
        long clientId = firstClientId(login("dispatcher", "dispatcher123"));
        long rideId = createRide(userToken, clientId, "2027-03-07T08:00:00", 1, null);

        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": 1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    // === Démarrage / achèvement / libération ===============================

    @Test
    void demarrerCourseNonAssigneeRenvoie409() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-03-08T08:00:00", 1, null);

        // EN_ATTENTE → démarrage interdit
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_OPERATION"));
    }

    @Test
    void cycleCompletAssignerDemarrerTerminerLibereLesRessources() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long jeanId = driverIdByLicense(token, "B-123456");
        long rideId = createRide(token, clientId, "2027-04-20T09:00:00", 2, 15.0);

        // 1. Attribution
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": " + jeanId
                                + ", \"overrideReason\": \"Seul candidat éligible\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNEE"));

        // 2. Démarrage → chauffeur et véhicule passent EN_COURSE
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_COURS"))
                .andExpect(jsonPath("$.startedAt").exists());

        mockMvc.perform(get("/api/v1/drivers/" + jeanId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_COURSE"));

        // 3. Achèvement : montant final, commission calculée côté serveur
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/complete")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"finalFare": 20000, "supplement": 0, "discount": 0,
                                 "actualDistanceKm": 15.5}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERMINEE"))
                .andExpect(jsonPath("$.finalFare").exists())
                .andExpect(jsonPath("$.commissionAmount").exists())
                .andExpect(jsonPath("$.driverIncome").exists())
                .andExpect(jsonPath("$.finishedAt").exists());

        // 4. Les ressources sont libérées
        mockMvc.perform(get("/api/v1/drivers/" + jeanId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISPONIBLE"));

        long vehicleId = vehicleIdByPlate(token, "1234 TB");
        mockMvc.perform(get("/api/v1/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISPONIBLE"));

        // 5. Le kilométrage est mis à jour et journalisé
        mockMvc.perform(get("/api/v1/vehicles/" + vehicleId + "/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].note", containsString("Fin de course")));

        // 6. Une course terminée ne peut pas redémarrer
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_OPERATION"));
    }

    // === Annulation ========================================================

    @Test
    void annulationAvecMotifLibereEtConserveLeMotif() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-03-09T08:00:00", 1, null);

        mockMvc.perform(post("/api/v1/rides/" + rideId + "/cancel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Client injoignable\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ANNULEE"))
                .andExpect(jsonPath("$.cancellationReason").value("Client injoignable"))
                .andExpect(jsonPath("$.cancelledAt").exists());

        // Une course annulée ne peut ni démarrer, ni être attribuée
        mockMvc.perform(post("/api/v1/rides/" + rideId + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/rides/" + rideId + "/assign")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\": 1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void annulationSansMotifRenvoie400() throws Exception {
        String token = login("dispatcher", "dispatcher123");
        long clientId = firstClientId(token);
        long rideId = createRide(token, clientId, "2027-03-10T08:00:00", 1, null);

        mockMvc.perform(post("/api/v1/rides/" + rideId + "/cancel")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.reason").exists());
    }

    // === Visibilité par rôle ===============================================

    @Test
    void utilisateurNeVoitQueSesPropresCourses() throws Exception {
        String userToken = login("user", "user123");
        String adminToken = login("admin", "admin123");
        long clientId = firstClientId(login("dispatcher", "dispatcher123"));

        // Le USER crée sa propre demande
        long ownRide = createRide(userToken, clientId, "2027-03-11T08:00:00", 1, null);

        // Sa liste ne contient que ses courses
        mockMvc.perform(get("/api/v1/rides")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andExpect(jsonPath("$.content[*].createdBy", everyItem(is("user"))));

        // Il ne peut pas consulter la fiche d'une course créée par le dispatcher
        long dispatcherRide = firstRideIdByReference(adminToken, "C-2026-000001");
        mockMvc.perform(get("/api/v1/rides/" + dispatcherRide)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        // …mais bien la sienne
        mockMvc.perform(get("/api/v1/rides/" + ownRide)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ride.reference", containsString("C-")));
    }

    // === Utilitaires =======================================================

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return extractJsonField(result, "accessToken");
    }

    private long firstClientId(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/clients")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        return extractId(result);
    }

    private long createRide(String token, long clientId, String scheduledAt,
                            int passengers, Double distance) throws Exception {
        String json = rideJson(clientId, scheduledAt, passengers, distance);
        MvcResult result = mockMvc.perform(post("/api/v1/rides")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return extractId(result);
    }

    private String rideJson(long clientId, String scheduledAt, int passengers, Double distance) {
        String distanceJson = distance == null ? "null" : String.valueOf(distance);
        return """
                {"clientId": %d, "departureAddress": "Antananarivo, Analakely",
                 "destinationAddress": "Antananarivo, Ivandry",
                 "estimatedDistanceKm": %s, "scheduledAt": "%s",
                 "passengers": %d, "estimatedFare": 20000}"""
                .formatted(clientId, distanceJson, scheduledAt, passengers);
    }

    private long driverIdByLicense(String token, String license) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/drivers")
                        .param("q", license)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        return extractId(result);
    }

    private long vehicleIdByPlate(String token, String plate) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/vehicles")
                        .param("q", plate)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        return extractId(result);
    }

    private long firstRideIdByReference(String token, String reference) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/rides")
                        .param("q", reference)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        return extractId(result);
    }

    /** Licences des candidats dans l'ordre du classement (rang 1, 2, …). */
    private List<String> candidateLicenses(String token, long rideId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/rides/" + rideId + "/candidates")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\"licenseNumber\":\"([^\"]+)\"").matcher(body);
        List<String> licenses = new java.util.ArrayList<>();
        while (matcher.find()) {
            licenses.add(matcher.group(1));
        }
        return licenses;
    }

    private String extractJsonField(MvcResult result, String field) throws Exception {
        String body = result.getResponse().getContentAsString();
        String marker = "\"" + field + "\":\"";
        int start = body.indexOf(marker) + marker.length();
        int end = body.indexOf('"', start);
        return body.substring(start, end);
    }

    private long extractId(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString();
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\"id\":(\\d+)").matcher(body);
        if (!matcher.find()) {
            throw new IllegalStateException("Aucun id trouvé dans : " + body);
        }
        return Long.parseLong(matcher.group(1));
    }
}
