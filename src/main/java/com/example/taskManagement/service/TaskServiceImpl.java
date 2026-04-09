package com.example.taskManagement.service;

import com.example.taskManagement.domain.Status;
import com.example.taskManagement.domain.Task;
import com.example.taskManagement.exception.TaskNotFoundException;
import com.example.taskManagement.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    public TaskServiceImpl(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public Task create(Task task) {

        if (task.getTitle() == null || task.getDueDate() == null) {
            throw new IllegalArgumentException("Title and due date are required");
        }

        if (task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be in the future");
        }

        if (task.getStatus() == null) {
            task.setStatus(Status.PENDING);
        }
        return repository.save(task);
    }

    @Override
    public Task get(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found"));
    }

    @Override
    public Task update(String id, Task task) {

        Task existing = get(id);

        if (task.getTitle() != null) {
            existing.setTitle(task.getTitle());
        }

        if (task.getDescription() != null) {
            existing.setDescription(task.getDescription());
        }

        if (task.getStatus() != null) {
            existing.setStatus(task.getStatus());
        }

        if (task.getDueDate() != null) {
            if (task.getDueDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Due date must be in the future");
            }
            existing.setDueDate(task.getDueDate());
        }

        return repository.save(existing);
    }

    @Override
    public Task patch(String id, Task updatedTask) {

        Task existing = get(id);

        if (updatedTask.getTitle() != null) {
            existing.setTitle(updatedTask.getTitle());
        }

        if (updatedTask.getDescription() != null) {
            existing.setDescription(updatedTask.getDescription());
        }

        if (updatedTask.getStatus() != null) {
            existing.setStatus(updatedTask.getStatus());
        }

        if (updatedTask.getDueDate() != null) {
            if (updatedTask.getDueDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Due date must be in the future");
            }
            existing.setDueDate(updatedTask.getDueDate());
        }
        return repository.save(existing);
    }

    @Override
    public List<Task> getAll(String status, int page, int size) {

        List<Task> tasks;

        if (status != null) {
            Status st;
            try {
                st = Status.valueOf(status);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Invalid status value");
            }
            tasks = new ArrayList<>(repository.findByStatus(st));
        } else {
            tasks = new ArrayList<>(repository.findAll());
        }

        tasks.sort(Comparator.comparing(Task::getDueDate));

        int start = page * size;
        int end = Math.min(start + size, tasks.size());

        if (start > tasks.size()) {
            return List.of();
        }
        return tasks.subList(start, end);
    }

    @Override
    public void delete(String id) {
        get(id);
        repository.deleteById(id);
    }
}
