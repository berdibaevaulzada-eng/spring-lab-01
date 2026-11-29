package kz.iitu.testingspringlab.repository;

import kz.iitu.testingspringlab.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}