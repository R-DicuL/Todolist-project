package com.km.spring.springboot.todolistproject.entity;

import com.km.spring.springboot.todolistproject.dto.Task;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "USERS")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*@OneToMany (fetch = FetchType.EAGER, cascade = CascadeType.ALL, mappedBy = "user_id")
    private List<TaskEntity> tasks;*/

    private String name;

    @Column(nullable = false, unique = true)
    private String username;

    private String password;

    @Column(nullable = false, unique = true)
    private String email;
}
