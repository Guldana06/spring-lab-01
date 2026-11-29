package com.example.springlab01;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task sampleTask;

    @BeforeEach
    void setUp() {
        sampleTask = new Task("Prepare lab report", false, LocalDateTime.now());
        sampleTask.setId(1L);
    }

    @Test
    @DisplayName("Creates task and calls repository save")
    void shouldCreateTaskSuccessfully() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Task result = taskService.createTask("Prepare lab report");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Prepare lab report", result.getTitle());
        assertFalse(result.isCompleted());
        assertNotNull(result.getCreatedAt());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Returns existing task by id and calls repository findById")
    void shouldGetTaskByIdWhenExists() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        Task result = taskService.getTaskById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Prepare lab report", result.getTitle());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Throws TaskNotFoundException when task is not found")
    void shouldThrowWhenTaskDoesNotExist() {
        when(taskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(TaskService.TaskNotFoundException.class, () -> taskService.getTaskById(404L));
        verify(taskRepository, times(1)).findById(404L);
    }

    @Test
    @DisplayName("Updates task completion status")
    void shouldUpdateCompletionStatus() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateCompletionStatus(1L, true);

        assertNotNull(updated);
        assertTrue(updated.isCompleted());
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(sampleTask);
    }

    @Test
    @DisplayName("Returns all tasks")
    void shouldReturnAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<Task> tasks = taskService.getAllTasks();

        assertEquals(1, tasks.size());
        assertEquals("Prepare lab report", tasks.get(0).getTitle());
        verify(taskRepository, times(1)).findAll();
    }
}