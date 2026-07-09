package com.payouts.tasks.service;

import com.payouts.tasks.dto.TaskCreateRequest;
import com.payouts.tasks.dto.UserInfo;
import com.payouts.tasks.entity.Task;
import com.payouts.tasks.entity.TaskStatus;
import com.payouts.tasks.exception.ApiException;
import com.payouts.tasks.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repo;

    public TaskService(TaskRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Task createTask(TaskCreateRequest data, UserInfo user) {
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Only admins can create tasks");
        }
        if (user.company() == null) {
            throw ApiException.badRequest("Admin must belong to a company");
        }

        Task task = new Task();
        task.setTitle(data.title());
        task.setDescription(data.description());
        task.setContractId(data.contractId());
        task.setContractorId(data.contractorId());
        task.setCompanyId(user.company());
        task.setAmount(data.amount());
        task.setDeadline(data.deadline());
        task.setStatus(TaskStatus.open);

        return repo.save(task);
    }

    @Transactional(readOnly = true)
    public Task getTask(Long taskId, UserInfo user) {
        Task task = repo.findById(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));

        checkAccess(task, user);
        return task;
    }

    @Transactional(readOnly = true)
    public List<Task> listTasks(UserInfo user) {
        if (user.isAdmin() && user.company() != null) {
            return repo.findByCompanyIdOrderByCreatedAtDesc(user.company());
        }
        return repo.findByContractorIdOrderByCreatedAtDesc(user.id());
    }

    @Transactional
    public Task updateStatus(Long taskId, String newStatus, UserInfo user) {
        Task task = repo.findById(taskId)
                .orElseThrow(() -> ApiException.notFound("Task not found"));

        checkAccess(task, user);

        TaskStatus nextStatus = TaskStatus.valueOf(newStatus);

        // Contractor can only move own tasks: open->in_progress, in_progress->done
        if (user.isContractor()) {
            if (!task.getContractorId().equals(user.id())) {
                throw ApiException.forbidden("Access denied");
            }
            if (nextStatus == TaskStatus.cancelled) {
                throw ApiException.forbidden("Contractors cannot cancel tasks");
            }
        }

        if (!task.canTransitionTo(nextStatus)) {
            throw ApiException.badRequest(
                    "Cannot transition from '" + task.getStatus() + "' to '" + newStatus + "'"
            );
        }

        task.setStatus(nextStatus);
        return repo.save(task);
    }

    @Transactional
    public void deleteTask(Long taskId, UserInfo user) {
        if (!user.isAdmin()) {
            throw ApiException.forbidden("Only admins can delete tasks");
        }

        Task task = repo.findById(taskId).orElse(null);
        if (task == null || !task.getCompanyId().equals(user.company())) {
            throw ApiException.notFound("Task not found");
        }

        repo.delete(task);
    }

    private void checkAccess(Task task, UserInfo user) {
        if (user.isAdmin()) {
            if (!task.getCompanyId().equals(user.company())) {
                throw ApiException.notFound("Task not found");
            }
        } else {
            if (!task.getContractorId().equals(user.id())) {
                throw ApiException.notFound("Task not found");
            }
        }
    }
}
