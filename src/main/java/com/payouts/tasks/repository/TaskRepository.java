package com.payouts.tasks.repository;

import com.payouts.tasks.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Task> findByContractorIdOrderByCreatedAtDesc(Long contractorId);
}
