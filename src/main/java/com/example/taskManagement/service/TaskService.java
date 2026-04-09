package com.example.taskManagement.service;

import com.example.taskManagement.domain.Task;

import java.util.List;

public interface TaskService {

    Task create(Task task);

    Task get(String id);

    Task update(String id, Task task);

    Task patch(String id, Task task);

    void delete(String id);

    List<Task> getAll(String status, int page, int size);
}
