package com.example.taskManagement.service;

import com.example.taskManagement.domain.Status;
import com.example.taskManagement.domain.Task;
import com.example.taskManagement.exception.TaskNotFoundException;
import com.example.taskManagement.repository.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.any;

class TaskServiceImplTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskServiceImpl service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTask_success() {
        Task task = new Task("1", "Title", "Desc", null, LocalDate.now().plusDays(1));

        when(repository.save(any(Task.class))).thenReturn(task);

        Task result = service.create(task);

        assertNotNull(result);
        assertEquals(Status.PENDING, result.getStatus());
        verify(repository, times(1)).save(task);
    }

    @Test
    void createTask_missingTitle() {
        Task task = new Task("1", null, "Desc", null, LocalDate.now().plusDays(1));

        assertThrows(IllegalArgumentException.class, () -> service.create(task));
    }

    @Test
    void createTask_pastDate() {
        Task task = new Task("1", "Title", "Desc", null, LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class, () -> service.create(task));
    }

    @Test
    void getTask_success() {
        Task task = new Task("1", "Title", "Desc", Status.PENDING, LocalDate.now().plusDays(1));

        when(repository.findById("1")).thenReturn(Optional.of(task));

        Task result = service.get("1");

        assertEquals("1", result.getId());
    }

    @Test
    void getTask_notFound() {
        when(repository.findById("1")).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.get("1"));
    }

    @Test
    void updateTask_success() {
        Task existing = new Task("1", "Old", "Desc", Status.PENDING, LocalDate.now().plusDays(1));
        Task update = new Task(null, "New", null, Status.DONE, LocalDate.now().plusDays(2));

        when(repository.findById("1")).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenReturn(existing);

        Task result = service.update("1", update);

        assertEquals("New", result.getTitle());
        assertEquals(Status.DONE, result.getStatus());
    }

    @Test
    void deleteTask_success() {
        Task task = new Task("1", "Title", "Desc", Status.PENDING, LocalDate.now().plusDays(1));

        when(repository.findById("1")).thenReturn(Optional.of(task));

        service.delete("1");

        verify(repository).deleteById("1");
    }

    @Test
    void getAll_withStatusFilter() {
        List<Task> tasks = List.of(
                new Task("1", "T1", "D", Status.DONE, LocalDate.now().plusDays(1))
        );

        when(repository.findByStatus(Status.DONE)).thenReturn(tasks);

        List<Task> result = service.getAll("DONE", 0, 5);

        assertEquals(1, result.size());
        assertEquals(Status.DONE, result.get(0).getStatus());
    }

    @Test
    void patchTask_partialUpdate() {
        Task existing = new Task("1", "Old", "Desc", Status.PENDING, LocalDate.now().plusDays(1));
        Task patch = new Task(null, null, null, Status.DONE, null);

        when(repository.findById("1")).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenReturn(existing);

        Task result = service.patch("1", patch);

        assertEquals(Status.DONE, result.getStatus());
        assertEquals("Old", result.getTitle());
    }
}