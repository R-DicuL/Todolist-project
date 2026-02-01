package com.km.spring.springboot.todolistproject.repository;

import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Modifying
    @Query("update TaskEntity te set te.status = :status where te.id = :id")

    void setStatus(@Param("id") Long id,
                   @Param("status") TaskStatus status);

}
