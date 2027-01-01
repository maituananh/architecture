package com.example.app.adapter.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.app.application.port.out.NoteRepository;
import com.example.app.domain.Note;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
        classes = PersistenceTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.jpa.hibernate.ddl-auto=validate")
@DisplayName("Adapter lưu ghi chú bằng JPA")
class JpaNotePersistenceAdapterTest {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    static {
        DATABASE.start();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getJdbcUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
    }

    @Autowired private NoteRepository notes;

    @Test
    @DisplayName("Lưu rồi đọc lại được y nguyên")
    void readsBackWhatWasSaved() {
        Note note =
                new Note(
                        UUID.randomUUID(),
                        "Mua sữa",
                        "Hai hộp",
                        Instant.parse("2027-01-01T08:00:00.123456Z"));

        notes.save(note);

        assertThat(notes.findById(note.id())).contains(note);
    }

    @Test
    @DisplayName("Mã không tồn tại thì không có gì")
    void findsNothingForAnUnknownId() {
        assertThat(notes.findById(UUID.randomUUID())).isEmpty();
    }
}
