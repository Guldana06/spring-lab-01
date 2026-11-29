package com.example.springlab01;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@WithMockUser
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private Task sampleTask(Long id, String title, boolean completed) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setCompleted(completed);
        task.setCreatedAt(LocalDateTime.of(2026, 11, 29, 12, 0));
        return task;
    }

    @Test
    void createTask_shouldReturnCreated() throws Exception {
        Task created = sampleTask(1L, "Write controller test", false);
        when(taskService.createTask("Write controller test")).thenReturn(created);

        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Write controller test"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Write controller test"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void createTask_whenBlankTitle_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"   "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllTasks_shouldReturnOkList() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of(
                sampleTask(1L, "First task", false),
                sampleTask(2L, "Second task", true)
        ));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("First task"))
                .andExpect(jsonPath("$[1].completed").value(true));
    }

    @Test
    void getTaskById_whenNotFound_shouldReturnNotFound() throws Exception {
        when(taskService.getTaskById(99L))
                .thenThrow(new TaskService.TaskNotFoundException("Task not found: 99"));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found: 99"));
    }

    @Test
    void updateStatus_shouldReturnUpdatedTask() throws Exception {
        when(taskService.updateCompletionStatus(eq(1L), eq(true)))
                .thenReturn(sampleTask(1L, "Write controller test", true));

        mockMvc.perform(patch("/api/tasks/1/status")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"completed":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deleteTask_whenNotFound_shouldReturnNotFound() throws Exception {
        doThrow(new TaskService.TaskNotFoundException("Task not found: 10"))
                .when(taskService).deleteTask(10L);

        mockMvc.perform(delete("/api/tasks/10").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTask_whenExists_shouldReturnNoContent() throws Exception {
        doNothing().when(taskService).deleteTask(1L);

        mockMvc.perform(delete("/api/tasks/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
