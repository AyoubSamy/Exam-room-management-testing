package com.enset.exammanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest // Lance toute l'application (comme un vrai démarrage serveur)
@AutoConfigureMockMvc // Configure une sorte de "faux navigateur" pour faire des requêtes HTTP
@ActiveProfiles("test") // Utilise application-test.properties (souvent avec H2 db)
class ExamManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // L'outil qui permet de faire des GET/POST programmatiques

    @Autowired
    private ObjectMapper objectMapper; // L'outil qui transforme Objet Java <-> JSON

    @Test
    void shouldReturn401WhenNoToken() throws Exception {
        // Tente d'accéder aux salles sans Header Authorization
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isUnauthorized()); // Vérifie qu'on reçoit une erreur 401
    }

    @Test
    void shouldAllowAdminToListRooms() throws Exception {
        // 1. On s'authentifie pour récupérer un vrai token JWT
        String token = authenticate("admin", "admin123");

        // 2. On utilise ce token pour accéder à la route protégée
        mockMvc.perform(get("/api/rooms")
                        .header("Authorization", "Bearer " + token) // On colle le token
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // On espère un 200 OK
                .andExpect(jsonPath("$").isArray()); // On vérifie que la réponse est bien une liste JSON []
    }

    // Méthode utilitaire pour simuler le Login
    private String authenticate(String username, String password) throws Exception {
        // Prépare le JSON {"username": "...", "password": "..."}
        String jsonBody = objectMapper.writeValueAsString(Map.of(
                "username", username,
                "password", password
        ));

        // Fait une requête POST sur /login
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andReturn();

        // Lit la réponse pour extraire le token
        String responseBody = result.getResponse().getContentAsString();
        // Ici on suppose que le retour est {"token": "eyJh..."}
        String token = objectMapper.readTree(responseBody).get("token").asText();
        
        assertThat(token).isNotBlank(); // Vérifie qu'on a bien reçu quelque chose
        return token;
    }
}