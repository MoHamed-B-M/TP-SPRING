package hamabenhama.spring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentApiIntegrationTest {

    @LocalServerPort
    private int port;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private String loginToken() {
        RestClient client = RestClient.builder().baseUrl(baseUrl()).build();
        Map<?, ?> response = client.post()
                .uri("/api/auth/login")
                .body(Map.of("username", "admin", "password", "password"))
                .retrieve()
                .body(Map.class);
        assertThat(response).isNotNull();
        assertThat(response.get("token")).isNotNull();
        return (String) response.get("token");
    }

    @Test
    void postGetPutDeleteStudent() {
        String token = loginToken();
        RestClient client = RestClient.builder()
                .baseUrl(baseUrl())
                .defaultHeader("Authorization", "Bearer " + token)
                .defaultHeader("Content-Type", "application/json")
                .build();

        // POST create
        Map<?, ?> created = client.post()
                .uri("/api/students")
                .body(Map.of("name", "Integration Student", "level", "L1"))
                .retrieve()
                .body(Map.class);
        assertThat(created).isNotNull();
        Long id = ((Number) created.get("id")).longValue();
        assertThat(id).isNotNull();

        // GET by id
        Map<?, ?> fetched = client.get()
                .uri("/api/students/{id}", id)
                .retrieve()
                .body(Map.class);
        assertThat(fetched.get("name")).isEqualTo("Integration Student");

        // PUT update
        Map<?, ?> updated = client.put()
                .uri("/api/students/{id}", id)
                .body(Map.of("name", "Updated Student", "level", "L2"))
                .retrieve()
                .body(Map.class);
        assertThat(updated.get("name")).isEqualTo("Updated Student");
        assertThat(updated.get("level")).isEqualTo("L2");

        // DELETE
        client.delete()
                .uri("/api/students/{id}", id)
                .retrieve()
                .toBodilessEntity();

        // GET deleted -> 404 (expect error)
        try {
            client.get().uri("/api/students/{id}", id).retrieve().body(Map.class);
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            assertThat(e.getStatusCode().value()).isEqualTo(404);
        }
    }
}