package com.app.service;

import com.app.dto.TaskRequest;
import com.app.model.Task;
import com.app.model.TaskStatus;
import com.app.model.User;
import com.app.repository.TaskRepository;
import com.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public Task create(TaskRequest request) {
        User owner = getCurrentUser();

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.TODO)
                .owner(owner)
                .build();

        return taskRepository.save(task);
    }

    public List<Task> getMyTasks() {
        return taskRepository.findByOwnerId(getCurrentUser().getId());
    }

    public Task update(Long id, TaskRequest request) {
        Task task = getTaskForCurrentUser(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        taskRepository.delete(getTaskForCurrentUser(id));
    }

    private Task getTaskForCurrentUser(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        User current = getCurrentUser();

        if (!task.getOwner().getId().equals(current.getId())) {
            throw new RuntimeException("Access denied");
        }

        return task;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}