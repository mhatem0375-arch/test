package com.formation.catalogue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProduitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void helloRetourneUnMessage() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bienvenue sur le catalogue DevOps"));
    }

    @Test
    void listerLesProduits() throws Exception {
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void produitInexistantRetourne404() throws Exception {
        mockMvc.perform(get("/api/produits/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creerUnProduit() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Webcam\",\"prix\":39.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nom").value("Webcam"));
    }

    @Test
    void creerUnProduitInvalideRetourne400() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"prix\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void supprimerUnProduitInexistantRetourne404() throws Exception {
        mockMvc.perform(delete("/api/produits/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void healthEstUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
