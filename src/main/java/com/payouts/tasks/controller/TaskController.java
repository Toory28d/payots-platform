package com.payouts.tasks.controller;

import com.payouts.tasks.dto.TaskCreateRequest;
import com.payouts.tasks.dto.TaskResponse;
import com.payouts.tasks.dto.TaskStatusUpdateRequest;
import com.payouts.tasks.dto.UserInfo;
import com.payouts.tasks.entity.Task;
import com.payouts.tasks.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping({"", "/"})
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid @RequestBody TaskCreateRequest data,
                                    @AuthenticationPrincipal UserInfo user) {
        Task task = taskService.createTask(data, user);
        return TaskResponse.from(task);
    }

    @GetMapping({"", "/"})
    public List<TaskResponse> listTasks(@AuthenticationPrincipal UserInfo user) {
        return taskService.listTasks(user).stream().map(TaskResponse::from).toList();
    }

    @GetMapping({"/{taskId}", "/{taskId}/"})
    public TaskResponse getTask(@PathVariable Long taskId,
                                 @AuthenticationPrincipal UserInfo user) {
        Task task = taskService.getTask(taskId, user);
        return TaskResponse.from(task);
    }

    @PatchMapping({"/{taskId}/status", "/{taskId}/status/"})
    public TaskResponse updateTaskStatus(@PathVariable Long taskId,
                                          @Valid @RequestBody TaskStatusUpdateRequest data,
                                          @AuthenticationPrincipal UserInfo user) {
        Task task = taskService.updateStatus(taskId, data.status(), user);
        return TaskResponse.from(task);
    }

    @DeleteMapping({"/{taskId}", "/{taskId}/"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long taskId,
                            @AuthenticationPrincipal UserInfo user) {
        taskService.deleteTask(taskId, user);
    }
}
