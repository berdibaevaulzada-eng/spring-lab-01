package kz.iitu.testingspringlab.controller;

import kz.iitu.testingspringlab.entity.Task;
import kz.iitu.testingspringlab.exception.TaskNotFoundException;
import kz.iitu.testingspringlab.service.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task("Study Spring");
        task.setId(1L);
    }

    @Test
    void getAllTasks() throws Exception {
        when(taskService.getAllTasks())
                .thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Study Spring"))
                .andExpect(jsonPath("$[0].completed").value(false));

        verify(taskService).getAllTasks();
    }

    @Test
    void getTaskById() throws Exception {
        when(taskService.getTaskById(1L))
                .thenReturn(task);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Study Spring"))
                .andExpect(jsonPath("$.completed").value(false));

        verify(taskService).getTaskById(1L);
    }

    @Test
    void createTask() throws Exception {
        when(taskService.createTask("Study Spring"))
                .thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Study Spring"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Study Spring"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.creationDate").exists());

        verify(taskService).createTask("Study Spring");
    }

    @Test
    void createTaskWithInvalidTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":""}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void getNonexistentTask() throws Exception {
        when(taskService.getTaskById(99L))
                .thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Task not found with ID: 99"));

        verify(taskService).getTaskById(99L);
    }
}