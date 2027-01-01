package com.example.app;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Gọi ứng dụng thật qua HTTP, với PostgreSQL thật. */
@DisplayName("API ghi chú")
class NoteApiTest {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private static ConfigurableApplicationContext application;

    @BeforeAll
    static void startApplication() {
        DATABASE.start();
        application =
                SpringApplication.run(
                        Application.class,
                        "--server.port=0",
                        "--spring.datasource.url=" + DATABASE.getJdbcUrl(),
                        "--spring.datasource.username=" + DATABASE.getUsername(),
                        "--spring.datasource.password=" + DATABASE.getPassword());
    }

    @AfterAll
    static void stopApplication() {
        if (application != null) {
            application.close();
        }
        DATABASE.stop();
    }

    @Test
    @DisplayName("Tạo trả 201 kèm địa chỉ, và xem lại được")
    void createsAndReadsANote() throws Exception {
        HttpResponse<String> created = post("{\"title\":\"Mua sữa\",\"body\":\"Hai hộp\"}");

        assertThat(created.statusCode()).isEqualTo(201);
        String location = created.headers().firstValue("Location").orElseThrow();
        HttpResponse<String> read = get(location);
        assertThat(read.statusCode()).isEqualTo(200);
        assertThat(read.body()).isEqualTo(created.body()).contains("\"title\":\"Mua sữa\"");
    }

    @Test
    @DisplayName("Mã không tồn tại trả 404")
    void answers404ForAnUnknownNote() throws Exception {
        assertThat(get("/api/notes/" + UUID.randomUUID()).statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("Thiếu tiêu đề trả 400")
    void answers400ForABlankTitle() throws Exception {
        assertThat(post("{\"title\":\" \"}").statusCode()).isEqualTo(400);
    }

    private static HttpResponse<String> post(String json) throws Exception {
        HttpRequest request =
                HttpRequest.newBuilder(uri("/api/notes"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();
        return HTTP.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> get(String path) throws Exception {
        return HTTP.send(
                HttpRequest.newBuilder(uri(path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static URI uri(String path) {
        String port = application.getEnvironment().getProperty("local.server.port");
        return URI.create("http://localhost:" + port).resolve(path);
    }
}
