package com.km.spring.springboot.todolistproject.repository;

import com.km.spring.springboot.todolistproject.entity.TaskEntity;
import com.km.spring.springboot.todolistproject.entity.TaskStatus;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Modifying
    @Query("UPDATE TaskEntity t SET t.status = :status WHERE t.id = :id")
    void setStatus(@Param("id") Long id, @Param("status") TaskStatus status);

    List<TaskEntity> findByUserId(Long userId);


    @Query("SELECT t FROM TaskEntity t WHERE t.user.id = :userId " +
            "AND t.status = :status " +
            "AND t.endDate < :now")
    List<TaskEntity> findByUserIdAndStatusAndEndDateBefore(
            @Param("userId") Long userId,
            @Param("status") TaskStatus status,
            @Param("now") LocalDateTime now
    );

    @Modifying
    @Transactional
    @Query("UPDATE TaskEntity t SET t.status = 'FAILED' " +
            "WHERE t.status = 'ACTIVE' " +
            "AND t.endDate < :now")
    int markAllExpiredTasksAsFailed(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM TaskEntity t WHERE t.status = 'ACTIVE' AND t.endDate BETWEEN :from AND :to")
    List<TaskEntity> findByStatusAndEndDateBetween(
            @Param("status") TaskStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

}
