package br.com.useautentica.backend.controller.admin;

import br.com.useautentica.backend.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SizeAdminControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${admin.seed.email}")
    private String adminEmail;

    @Value("${admin.seed.password}")
    private String adminPassword;

    private String adminToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", adminEmail,
                                "password", adminPassword
                        ))))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void createsSizeWhenAuthenticatedAsAdmin() throws Exception {
        mockMvc.perform(post("/api/admin/sizes")
                        .header("Authorization", "Bearer " + adminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", shortName(),
                                "displayOrder", 1
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void updatesSize() throws Exception {
        String token = adminToken();
        MvcResult createResult = mockMvc.perform(post("/api/admin/sizes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", shortName(),
                                "displayOrder", 1
                        ))))
                .andReturn();
        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();
        String newName = shortName();

        mockMvc.perform(put("/api/admin/sizes/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", newName,
                                "displayOrder", 2
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(newName))
                .andExpect(jsonPath("$.displayOrder").value(2));
    }

    @Test
    void deactivatesSize() throws Exception {
        String token = adminToken();
        MvcResult createResult = mockMvc.perform(post("/api/admin/sizes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", shortName(),
                                "displayOrder", 1
                        ))))
                .andReturn();
        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/admin/sizes/{id}/active", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("active", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deletesUnusedSize() throws Exception {
        String token = adminToken();
        String id = createSize(token);

        mockMvc.perform(delete("/api/admin/sizes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/admin/sizes/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("SIZE_NOT_FOUND"));
    }

    @Test
    void rejectsDeleteWhenSizeIsUsedByVariant() throws Exception {
        String token = adminToken();
        String sizeId = createSize(token);

        String categoryId = createEntity(token, "/api/admin/categories",
                Map.of("name", "Categoria " + UUID.randomUUID()));
        String productId = createEntity(token, "/api/admin/products", Map.of(
                "name", "Camiseta " + UUID.randomUUID(),
                "price", 89.90,
                "categoryId", categoryId));
        String colorId = createEntity(token, "/api/admin/colors", Map.of(
                "name", "Cor " + UUID.randomUUID(),
                "hexCode", "#FF0000"));

        mockMvc.perform(post("/api/admin/products/{productId}/variants", productId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "sizeId", sizeId, "colorId", colorId, "stockQuantity", 5))))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/admin/sizes/{id}", sizeId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("SIZE_IN_USE"));
    }

    @Test
    void rejectsCreateWithoutToken() throws Exception {
        mockMvc.perform(post("/api/admin/sizes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Sem token", "displayOrder", 1))))
                .andExpect(status().isUnauthorized());
    }

    private String shortName() {
        return "T" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String createSize(String token) throws Exception {
        return createEntity(token, "/api/admin/sizes", Map.of("name", shortName(), "displayOrder", 1));
    }

    private String createEntity(String token, String path, Map<String, Object> body) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }
}
