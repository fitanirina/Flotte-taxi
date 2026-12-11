package com.example.taxifleet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration des statistiques, des revenus et des paramètres admin.
 * Scénarios du cahier des charges : CA sur courses TERMINEE uniquement,
 * agrégats par période, restriction des rôles, somme des poids = 1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class StatisticsSettingsTest {

    @Autowired
    private MockMvc mockMvc;

    // === Revenus ===========================================================

    @Test
    void revenusCalculentSurLesCoursesTermineesUniquement() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(get("/api/v1/statistics/revenue")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                // Les données de démo contiennent au moins 5 courses terminées
                .andExpect(jsonPath("$.rideCount", greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$.totalRevenue").exists())
                .andExpect(jsonPath("$.totalCommission").exists())
                .andExpect(jsonPath("$.totalDriverIncome").exists())
                .andExpect(jsonPath("$.averagePerRide").exists())
                .andExpect(jsonPath("$.byDriver").isNotEmpty())
                .andExpect(jsonPath("$.byVehicle").isNotEmpty())
                .andExpect(jsonPath("$.daily").isNotEmpty());
    }

    @Test
    void revenusFiltrablesParChauffeur() throws Exception {
        String token = login("admin", "admin123");
        long jeanId = driverIdByLicense(token, "B-123456");

        mockMvc.perform(get("/api/v1/statistics/revenue")
                        .param("driverId", String.valueOf(jeanId))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rideCount", greaterThanOrEqualTo(1)))
                // Uniquement les courses de ce chauffeur dans la ventilation
                .andExpect(jsonPath("$.byDriver", hasSize(1)))
                .andExpect(jsonPath("$.byDriver[0].id").value((int) jeanId));
    }

    // === Activité ==========================================================

    @Test
    void statistiquesActiviteCompletes() throws Exception {
        String token = login("manager", "manager123");

        mockMvc.perform(get("/api/v1/statistics/activity")
                        .param("from", "2026-01-01T00:00:00")
                        .param("to", "2027-12-31T23:59:59")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRides", greaterThanOrEqualTo(12)))
                // Les 5 statuts de courses sont toujours présents (même à 0)
                .andExpect(jsonPath("$.ridesByStatus", hasSize(5)))
                .andExpect(jsonPath("$.ridesByDriver").isNotEmpty())
                .andExpect(jsonPath("$.mostActiveDriver").exists())
                .andExpect(jsonPath("$.cancellationRate").exists())
                .andExpect(jsonPath("$.totalDistanceKm").exists())
                .andExpect(jsonPath("$.averageDistanceKm").exists())
                .andExpect(jsonPath("$.driversByStatus").isNotEmpty());
    }

    @Test
    void statistiquesFlotteCompletes() throws Exception {
        String token = login("manager", "manager123");

        mockMvc.perform(get("/api/v1/statistics/fleet")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driversByStatus", hasSize(5)))
                .andExpect(jsonPath("$.vehiclesByStatus", hasSize(4)))
                .andExpect(jsonPath("$.totalDrivers", greaterThanOrEqualTo(8)))
                .andExpect(jsonPath("$.totalVehicles", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.activeVehicles", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.vehiclesUsedInPeriod").exists())
                .andExpect(jsonPath("$.utilizationRate").exists());
    }

    @Test
    void statistiquesInterditesAuRoleDispatcher() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/statistics/revenue")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    // === Disponibilité =====================================================

    @Test
    void disponibiliteRetourneChauffeursEtVehicules() throws Exception {
        String token = login("dispatcher", "dispatcher123");

        mockMvc.perform(get("/api/v1/fleet/availability")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.drivers").isNotEmpty())
                .andExpect(jsonPath("$.vehicles").isNotEmpty())
                .andExpect(jsonPath("$.generatedAt").exists());
    }

    // === Paramètres : algorithme d'attribution =============================

    @Test
    void parametresScoringLisiblesParAdmin() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(get("/api/v1/settings/scoring")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].code").exists())
                .andExpect(jsonPath("$[0].weight").exists())
                .andExpect(jsonPath("$[0].label").exists());
    }

    @Test
    void miseAJourScoringAvecSommeInvalideRenvoie400() throws Exception {
        String token = login("admin", "admin123");

        // Somme = 0,95 au lieu de 1 → refusé
        mockMvc.perform(put("/api/v1/settings/scoring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"weights": [
                                  {"code": "DISTANCE", "weight": 0.25},
                                  {"code": "PICKUP_TIME", "weight": 0.20},
                                  {"code": "RECENT_RIDES", "weight": 0.15},
                                  {"code": "IDLE_TIME", "weight": 0.15},
                                  {"code": "LOAD_BALANCE", "weight": 0.10},
                                  {"code": "VEHICLE_MATCH", "weight": 0.10}
                                ]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"))
                .andExpect(jsonPath("$.message", containsString("1")));
    }

    @Test
    void miseAJourScoringValideEtCritereManquantRefuse() throws Exception {
        String token = login("admin", "admin123");

        // Somme = 1 → accepté
        mockMvc.perform(put("/api/v1/settings/scoring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoringJson("0.30")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)));

        // Un critère manquant → refusé
        mockMvc.perform(put("/api/v1/settings/scoring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"weights": [
                                  {"code": "DISTANCE", "weight": 0.50},
                                  {"code": "PICKUP_TIME", "weight": 0.50}
                                ]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));
    }

    @Test
    void parametresScoringInterditsAuManager() throws Exception {
        String token = login("manager", "manager123");

        mockMvc.perform(put("/api/v1/settings/scoring")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scoringJson("0.30")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    // === Paramètres financiers =============================================

    @Test
    void parametresFinanceVisiblesEtModifiablesParAdmin() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(get("/api/v1/settings/finance")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commissionType").value("PERCENTAGE"))
                .andExpect(jsonPath("$.currency").value("MGA"))
                .andExpect(jsonPath("$.timezone").value("Africa/Antananarivo"));

        mockMvc.perform(put("/api/v1/settings/finance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"commissionType": "PERCENTAGE",
                                 "commissionValue": 12,
                                 "currency": "MGA",
                                 "timezone": "Africa/Antananarivo"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commissionType").value("PERCENTAGE"))
                .andExpect(jsonPath("$.currency").value("MGA"));
    }

    @Test
    void pourcentageDeCommissionSuperieurA100Renvoie400() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(put("/api/v1/settings/finance")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"commissionType": "PERCENTAGE",
                                 "commissionValue": 150}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));
    }

    // === Utilitaires =======================================================

    /** JSON des 6 poids dont le premier vaut le paramètre (somme toujours égale à 1). */
    private String scoringJson(String distanceWeight) {
        return """
                {"weights": [
                  {"code": "DISTANCE", "weight": %s},
                  {"code": "PICKUP_TIME", "weight": 0.20},
                  {"code": "RECENT_RIDES", "weight": 0.15},
                  {"code": "IDLE_TIME", "weight": 0.15},
                  {"code": "LOAD_BALANCE", "weight": 0.10},
                  {"code": "VEHICLE_MATCH", "weight": 0.10}
                ]}""".formatted(distanceWeight);
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        String marker = "\"accessToken\":\"";
        int start = body.indexOf(marker) + marker.length();
        return body.substring(start, body.indexOf('"', start));
    }

    private long driverIdByLicense(String token, String license) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/drivers")
                        .param("q", license)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\"id\":(\\d+)").matcher(body);
        if (!matcher.find()) {
            throw new IllegalStateException("Aucun id trouvé dans : " + body);
        }
        return Long.parseLong(matcher.group(1));
    }
}
