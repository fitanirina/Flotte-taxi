package com.example.taxifleet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration des modules CRUD (base H2 en mémoire, données de démo).
 * Scénarios du cahier des charges : 401/403/404/409, recherches et filtres,
 * archivage logique, historique des véhicules.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class CrudModulesTest {

    @Autowired
    private MockMvc mockMvc;

    // === Chauffeurs ========================================================

    @Test
    void creationChauffeurValideRenvoie201() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Test",
                                  "lastName": "Testeur",
                                  "phone": "0349998877",
                                  "licenseNumber": "B-TEST01",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10"
                                }"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/v1/drivers/")))
                .andExpect(jsonPath("$.licenseNumber").value("B-TEST01"))
                .andExpect(jsonPath("$.status").value("DISPONIBLE"))
                .andExpect(jsonPath("$.archived").value(false));
    }

    @Test
    void creationChauffeurSansTelephoneRenvoie400() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Sans",
                                  "lastName": "Telephone",
                                  "licenseNumber": "B-NOPHONE",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10"
                                }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.phone").exists());
    }

    @Test
    void creationChauffeurAvecPermisDejaUtiliseRenvoie409() throws Exception {
        String token = login("admin", "admin123");

        // B-123456 est déjà utilisé par le chauffeur de la démo (Jean Rakoto)
        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Double",
                                  "lastName": "Permis",
                                  "phone": "0341110000",
                                  "licenseNumber": "B-123456",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10"
                                }"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void creationChauffeurAvecRoleUserRenvoie403() throws Exception {
        String token = login("user", "user123");

        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Interdit",
                                  "lastName": "Role",
                                  "phone": "0340001111",
                                  "licenseNumber": "B-FORBIDDEN",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10"
                                }"""))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void chauffeurInexistantRenvoie404() throws Exception {
        String token = login("manager", "manager123");

        mockMvc.perform(get("/api/v1/drivers/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void rechercheChauffeursParStatut() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/drivers")
                        .param("status", "DISPONIBLE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andExpect(jsonPath("$.content[*].status", everyItem(is("DISPONIBLE"))));
    }

    @Test
    void rechercheChauffeursAvecPermisExpire() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/drivers")
                        .param("license", "EXPIRED")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                // B-345678 (permis expiré en janvier 2026) doit être présent
                .andExpect(jsonPath("$.content[*].licenseNumber", hasItem("B-345678")))
                // B-678901 (valide jusqu'en 2028) ne doit jamais apparaître
                .andExpect(jsonPath("$.content[*].licenseNumber", not(hasItem("B-678901"))));
    }

    @Test
    void rechercheTextuelleSurLesChauffeurs() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/drivers")
                        .param("q", "rakoto")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andExpect(jsonPath("$.content[*].lastName", hasItem("Rakoto")));
    }

    @Test
    void archivageChauffeurLeMasqueDeLaListe() throws Exception {
        String token = login("admin", "admin123");

        // Création
        MvcResult creation = mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Archive",
                                  "lastName": "Testeur",
                                  "phone": "0347776655",
                                  "licenseNumber": "B-ARCH01",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10"
                                }"""))
                .andExpect(status().isCreated())
                .andReturn();
        long id = extractId(creation);

        // Archivage logique
        mockMvc.perform(delete("/api/v1/drivers/" + id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // Plus dans la liste par défaut…
        mockMvc.perform(get("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].licenseNumber", not(hasItem("B-ARCH01"))));

        // …mais visible avec archived=true
        mockMvc.perform(get("/api/v1/drivers")
                        .param("archived", "true")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].licenseNumber", hasItem("B-ARCH01")));
    }

    // === Véhicules =========================================================

    @Test
    void creationVehiculeValideRenvoie201() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "plateNumber": "TX-900",
                                  "brand": "Toyota",
                                  "model": "Yaris",
                                  "modelYear": 2024,
                                  "capacity": 4
                                }"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plateNumber").value("TX-900"))
                .andExpect(jsonPath("$.status").value("DISPONIBLE"))
                .andExpect(jsonPath("$.mileage").exists());
    }

    @Test
    void creationVehiculeAvecImmatriculationDejaUtiliseeRenvoie409() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "plateNumber": "1234 TB",
                                  "brand": "Toyota",
                                  "model": "Corolla",
                                  "modelYear": 2021,
                                  "capacity": 4
                                }"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    @Test
    void changementStatutVehiculeEstJournaliseDansHistorique() throws Exception {
        String token = login("manager", "manager123");

        // On récupère l'identifiant du véhicule 4567 AB (V3)
        MvcResult recherche = mockMvc.perform(get("/api/v1/vehicles")
                        .param("q", "4567 AB")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        long vehicleId = extractId(recherche);

        // Changement de statut avec note
        mockMvc.perform(patch("/api/v1/vehicles/" + vehicleId + "/status")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"MAINTENANCE\",\"note\":\"Vidange programmée\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        // L'historique contient la ligne, avec l'auteur
        mockMvc.perform(get("/api/v1/vehicles/" + vehicleId + "/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].newStatus").value("MAINTENANCE"))
                .andExpect(jsonPath("$[0].note").value("Vidange programmée"))
                .andExpect(jsonPath("$[0].changedBy").value("manager"));
    }

    @Test
    void unVehiculeNePeutEtreAssocieADeuxChauffeurs() throws Exception {
        String token = login("admin", "admin123");

        // Création d'un véhicule dédié à ce test
        MvcResult creationVehicule = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "plateNumber": "TX-901",
                                  "brand": "Kia",
                                  "model": "Picanto",
                                  "modelYear": 2023,
                                  "capacity": 4
                                }"""))
                .andExpect(status().isCreated())
                .andReturn();
        long vehicleId = extractId(creationVehicule);

        // Premier chauffeur : association acceptée
        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Assoc",
                                  "lastName": "Un",
                                  "phone": "0345550001",
                                  "licenseNumber": "B-ASSOC1",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10",
                                  "vehicleId": %d
                                }""".formatted(vehicleId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicle.plateNumber").value("TX-901"));

        // Deuxième chauffeur : même véhicule → 409
        mockMvc.perform(post("/api/v1/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Assoc",
                                  "lastName": "Deux",
                                  "phone": "0345550002",
                                  "licenseNumber": "B-ASSOC2",
                                  "licenseExpiryDate": "2028-12-31",
                                  "hireDate": "2026-01-10",
                                  "vehicleId": %d
                                }""".formatted(vehicleId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));
    }

    // === Clients ===========================================================

    @Test
    void creationClientValideRenvoie201() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/api/v1/clients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Client",
                                  "lastName": "Test",
                                  "phone": "0342221111"
                                }"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Client"))
                .andExpect(jsonPath("$.status").value("ACTIF"));
    }

    @Test
    void creationClientSansIdentiteRenvoie400() throws Exception {
        String token = login("admin", "admin123");

        // Ni prénom+nom, ni raison sociale → règle métier
        mockMvc.perform(post("/api/v1/clients")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"0343332222\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));
    }

    @Test
    void rechercheClientsParTexte() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/clients")
                        .param("q", "baobab")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andExpect(jsonPath("$.content[*].companyName", hasItem("Hôtel Baobab Antananarivo")));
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

    /** Lit un champ texte de premier niveau d'une réponse JSON. */
    private String extractJsonField(MvcResult result, String field) throws Exception {
        String body = result.getResponse().getContentAsString();
        String marker = "\"" + field + "\":\"";
        int start = body.indexOf(marker) + marker.length();
        int end = body.indexOf('"', start);
        return body.substring(start, end);
    }

    /** Lit le premier "id" numérique d'une réponse JSON. */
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
