package kz.iitu.testingspringlab.integration;

import kz.iitu.testingspringlab.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class TaskHttpTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void createTaskOverHttp() {
        Map<String, String> request = Map.of(
                "title", "HTTP Test Task"
        );

        ResponseEntity<Map> response =
                restTemplate.postForEntity(
                        "/api/tasks",
                        request,
                        Map.class
                );

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertNotNull(response.getBody().get("id"));

        assertEquals(
                "HTTP Test Task",
                response.getBody().get("title")
        );

        assertEquals(
                false,
                response.getBody().get("completed")
        );

        assertNotNull(
                response.getBody().get("creationDate")
        );
    }

    @Test
    void readTaskOverHttp() {
        Map<String, String> request = Map.of(
                "title", "Read HTTP Task"
        );

        ResponseEntity<Map> created =
                restTemplate.postForEntity(
                        "/api/tasks",
                        request,
                        Map.class
                );

        assertEquals(
                HttpStatus.CREATED,
                created.getStatusCode()
        );

        assertNotNull(created.getBody());

        Object id = created.getBody().get("id");

        assertNotNull(id);

        ResponseEntity<Map> response =
                restTemplate.getForEntity(
                        "/api/tasks/" + id,
                        Map.class
                );

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                id,
                response.getBody().get("id")
        );

        assertEquals(
                "Read HTTP Task",
                response.getBody().get("title")
        );

        assertEquals(
                false,
                response.getBody().get("completed")
        );

        assertNotNull(
                response.getBody().get("creationDate")
        );
    }
}