package com.km.spring.springboot.todolistproject.repository;

import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

}
