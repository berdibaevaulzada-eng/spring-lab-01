package kz.iitu.testingspringlab.repository;

import kz.iitu.testingspringlab.entity.Task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void saveAndRetrieveTwoTasks() {
        Task first = new Task("Study Spring");
        Task second = new Task("Write Tests");

        second.setCompleted(true);

        taskRepository.save(first);
        taskRepository.save(second);

        entityManager.flush();
        entityManager.clear();

        List<Task> tasks = taskRepository.findAll();

        assertEquals(2, tasks.size());

        Task savedFirst = taskRepository.findById(first.getId())
                .orElseThrow();

        Task savedSecond = taskRepository.findById(second.getId())
                .orElseThrow();

        assertEquals("Study Spring", savedFirst.getTitle());
        assertFalse(savedFirst.isCompleted());

        assertEquals("Write Tests", savedSecond.getTitle());
        assertTrue(savedSecond.isCompleted());

        assertNotNull(savedFirst.getCreationDate());
        assertNotNull(savedSecond.getCreationDate());
    }

    @Test
    void findTaskById() {
        Task task = taskRepository.save(
                new Task("Learn JPA")
        );

        entityManager.flush();
        entityManager.clear();

        Task result = taskRepository.findById(task.getId())
                .orElseThrow();

        assertEquals(task.getId(), result.getId());
        assertEquals("Learn JPA", result.getTitle());
        assertFalse(result.isCompleted());
    }

    @Test
    void updateTaskCompletionStatus() {
        Task task = taskRepository.save(
                new Task("Complete Laboratory")
        );

        task.setCompleted(true);
        taskRepository.save(task);

        entityManager.flush();
        entityManager.clear();

        Task result = taskRepository.findById(task.getId())
                .orElseThrow();

        assertTrue(result.isCompleted());
        assertEquals("Complete Laboratory", result.getTitle());
    }

    @Test
    void deleteTask() {
        Task task = taskRepository.save(
                new Task("Temporary Task")
        );

        Long id = task.getId();

        taskRepository.delete(task);

        entityManager.flush();
        entityManager.clear();

        assertTrue(taskRepository.findById(id).isEmpty());
    }
}