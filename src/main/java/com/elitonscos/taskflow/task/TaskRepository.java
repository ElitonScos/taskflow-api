package com.elitonscos.taskflow.task;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByOrderByStatusAscPositionAsc();

    List<Task> findByStatusOrderByPositionAsc(TaskStatus status);
}
