package com.perutravel.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PeruTravelBackendIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String payload = """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }

    @Test
    @Order(1)
    void publicCatalogAndNearbyWorkWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/places").param("region", "Puno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].region").value("Puno"));

        mockMvc.perform(get("/api/places/nearby")
                        .param("lat", "-15.8402")
                        .param("lng", "-70.0219")
                        .param("radiusKm", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].distanceKm").isNumber());

        mockMvc.perform(get("/api/businesses").param("region", "Puno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7));

        mockMvc.perform(get("/api/recommendations")
                        .param("lat", "-15.8402")
                        .param("lng", "-70.0219"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reason").isNotEmpty());
    }

    @Test
    @Order(2)
    void authRejectsInvalidCredentialsAndEnforcesRoles() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"viajero@perutravel.app\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());

        String userToken = loginAndGetToken("viajero@perutravel.app", "Viajero123!");
        String adminToken = loginAndGetToken("admin@perutravel.app", "Admin123!");

        // USER no puede listar todos los usuarios
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        // ADMIN sí puede listar usuarios
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").isNotEmpty());
    }

    @Test
    @Order(3)
    void userCannotCreateBusinessButOwnerCan() throws Exception {
        String userToken = loginAndGetToken("viajero@perutravel.app", "Viajero123!");
        String ownerToken = loginAndGetToken("negocio@perutravel.app", "Negocio123!");

        String bizJson = """
                {
                  "name": "Café Titicaca Test",
                  "description": "Café de altura cerca de la plaza.",
                  "category": "RESTAURANTE",
                  "region": "Puno",
                  "address": "Jr. Lima 100, Puno",
                  "schedule": "08:00 - 20:00",
                  "contactPhone": "+51 951 111 222",
                  "contactEmail": "cafe@test.pe",
                  "latitude": -15.8402,
                  "longitude": -70.0280
                }
                """;

        mockMvc.perform(post("/api/businesses")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bizJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/businesses")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bizJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Café Titicaca Test"));
    }

    @Test
    @Order(4)
    void reviewsPreventDuplicatesAndEnforceOwnership() throws Exception {
        String registerJson = """
                {"name":"Lucía Prueba","email":"lucia.test@perutravel.app","password":"Password123!"}
                """;
        MvcResult reg = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andReturn();
        String luciaToken = objectMapper.readTree(reg.getResponse().getContentAsString()).get("accessToken").asText();

        // Puntuación inválida -> 400
        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + luciaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":\"lago-titicaca\",\"rating\":7,\"comment\":\"Fuera de rango\"}"))
                .andExpect(status().isBadRequest());

        // Crear reseña válida -> 201
        MvcResult created = mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + luciaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":\"lago-titicaca\",\"rating\":5,\"comment\":\"Excelente vista del lago\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String reviewId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        // Duplicado -> 409 Conflict
        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + luciaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placeId\":\"lago-titicaca\",\"rating\":4,\"comment\":\"Intentando duplicar\"}"))
                .andExpect(status().isConflict());

        // Editar reseña propia -> 200
        mockMvc.perform(put("/api/reviews/" + reviewId)
                        .header("Authorization", "Bearer " + luciaToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":4,\"comment\":\"Muy bueno, lleve abrigo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(4));

        // Otro usuario NO puede editar -> 403
        String otherToken = loginAndGetToken("viajero@perutravel.app", "Viajero123!");
        mockMvc.perform(put("/api/reviews/" + reviewId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":1,\"comment\":\"Editando ajena\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void itineraryCrudAndMoveItemFlowWorks() throws Exception {
        String userToken = loginAndGetToken("viajero@perutravel.app", "Viajero123!");

        MvcResult created = mockMvc.perform(post("/api/itineraries")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Escapada Puno\",\"startDateIso\":\"2027-02-10\",\"daysCount\":3,\"notes\":\"Candelaria\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.endDateIso").value("2027-02-12"))
                .andReturn();
        String itineraryId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        MvcResult itemRes = mockMvc.perform(post("/api/itineraries/" + itineraryId + "/items")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dayNumber\":1,\"sortOrder\":0,\"timeLabel\":\"08:00 AM\",\"title\":\"Tour Uros\",\"placeId\":\"islas-uros\",\"notes\":\"Puerto\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String itemId = objectMapper.readTree(itemRes.getResponse().getContentAsString()).get("id").asText();

        // Mover actividad al día 2
        mockMvc.perform(patch("/api/itineraries/" + itineraryId + "/items/" + itemId + "/move")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dayNumber\":2,\"sortOrder\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dayNumber").value(2));

        // Eliminar itinerario
        mockMvc.perform(delete("/api/itineraries/" + itineraryId)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNoContent());
    }
}
