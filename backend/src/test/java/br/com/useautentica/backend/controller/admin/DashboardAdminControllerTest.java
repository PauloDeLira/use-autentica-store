package br.com.useautentica.backend.controller.admin;

import br.com.useautentica.backend.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DashboardAdminControllerTest extends AbstractIntegrationTest {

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

    private String createEntity(String token, String path, Map<String, Object> body) throws Exception {
        MvcResult result = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void rejectsWithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard/whatsapp-clicks"))
                .andExpect(status().isUnauthorized());
    }

    // O banco e compartilhado por toda a suite, entao os totais do dashboard
    // dependem do que outros testes ja clicaram. Medir a variacao, nunca o
    // valor absoluto.
    private JsonNode dashboard(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/admin/dashboard/whatsapp-clicks")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void countsClicksAndRanksTopProducts() throws Exception {
        String token = adminToken();
        String categoryId = createEntity(token, "/api/admin/categories", Map.of("name", "Categoria " + UUID.randomUUID()));
        String productId = createEntity(token, "/api/admin/products", Map.of(
                "name", "Camiseta Oversized", "price", 89.90, "categoryId", categoryId));

        JsonNode before = dashboard(token);

        mockMvc.perform(post("/api/products/{id}/whatsapp-click", productId)).andExpect(status().isNoContent());
        mockMvc.perform(post("/api/products/{id}/whatsapp-click", productId)).andExpect(status().isNoContent());

        JsonNode after = dashboard(token);

        assertThat(after.get("clicksToday").asInt() - before.get("clicksToday").asInt()).isEqualTo(2);
        assertThat(after.get("clicksThisWeek").asInt() - before.get("clicksThisWeek").asInt()).isEqualTo(2);

        List<JsonNode> top = new ArrayList<>();
        after.get("topProducts").forEach(top::add);

        assertThat(top)
                .filteredOn(node -> node.get("productId").asText().equals(productId))
                .singleElement()
                .extracting(node -> node.get("clicks").asInt())
                .isEqualTo(2);

        assertThat(top.stream().map(node -> node.get("clicks").asInt()).toList())
                .isSortedAccordingTo(Comparator.reverseOrder());
    }
}
