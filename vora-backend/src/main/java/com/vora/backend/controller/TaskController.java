package com.vora.backend.controller;

import com.vora.backend.domain.Task;
import com.vora.backend.repository.TaskRepository;
import com.vora.backend.util.TextSanitizer;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping("/today")
    public List<Task> getTodayTasks() {
        List<Task> tasks = taskRepository.findAll();
        tasks.removeIf(task -> {
            if (!TextSanitizer.isUsable(task.getDescription())) {
                taskRepository.delete(task);
                return true;
            }
            task.setDescription(TextSanitizer.clean(task.getDescription()));
            return false;
        });
        return tasks;
    }

    @PutMapping("/{id}/complete")
    public Task completeTask(@PathVariable Long id) {
        Task task = taskRepository.findById(id).orElseThrow();
        task.setCompleted(true);
        return taskRepository.save(task);
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskRepository.deleteById(id);
    }
}
