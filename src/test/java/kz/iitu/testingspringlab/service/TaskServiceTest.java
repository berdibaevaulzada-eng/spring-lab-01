package kz.iitu.testingspringlab.service;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.exception.TaskNotFoundException;
import kz.iitu.testingspringlab.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private TaskRepository taskRepository;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        taskService = new TaskService(taskRepository);
    }

    @Test
    @DisplayName("Create a task successfully")
    void createTaskSuccessfully() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.setId(1L);
                    return task;
                });

        Task result = taskService.createTask("Study Spring");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Study Spring", result.getTitle());
        assertFalse(result.isCompleted());
        assertNotNull(result.getCreationDate());

        verify(taskRepository, times(1))
                .save(any(Task.class));
    }

    @Test
    @DisplayName("Retrieve an existing task")
    void retrieveExistingTask() {
        Task task = new Task("Study Spring");
        task.setId(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        Task result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Study Spring", result.getTitle());

        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Throw exception when task does not exist")
    void taskNotFound() {
        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.getTaskById(99L)
        );

        assertEquals(
                "Task not found with ID: 99",
                exception.getMessage()
        );

        verify(taskRepository).findById(99L);
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    @DisplayName("Update task completion status")
    void updateCompletionStatus() {
        Task task = new Task("Study Spring");
        task.setId(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.updateStatus(1L, true);

        assertTrue(result.isCompleted());
        assertEquals(1L, result.getId());
        assertEquals("Study Spring", result.getTitle());

        verify(taskRepository).findById(1L);
        verify(taskRepository).save(task);
    }

    @Test
    @DisplayName("Retrieve all tasks")
    void retrieveAllTasks() {
        Task first = new Task("Study Spring");
        Task second = new Task("Write Tests");

        when(taskRepository.findAll())
                .thenReturn(List.of(first, second));

        List<Task> result = taskService.getAllTasks();

        assertEquals(2, result.size());
        assertEquals("Study Spring", result.get(0).getTitle());
        assertEquals("Write Tests", result.get(1).getTitle());

        verify(taskRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Delete an existing task")
    void deleteExistingTask() {
        Task task = new Task("Study Spring");
        task.setId(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).findById(1L);
        verify(taskRepository, times(1)).delete(task);
    }
    @Test
    void createTaskWithNullTitleThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(null)
        );

        assertEquals("Title must not be empty", exception.getMessage());
        verifyNoInteractions(taskRepository);
    }

    @Test
    void createTaskWithBlankTitleThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask("   ")
        );

        assertEquals("Title must not be empty", exception.getMessage());
        verifyNoInteractions(taskRepository);
    }
}