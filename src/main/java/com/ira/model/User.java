package com.ira.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
    private Long userId;
    private String username;
    private String password;
    private String createdBy;
    private Date createdDt;
    private String updatedBy;
    private Date updatedDt;
    @Column(unique = true)
    private String apiKey;
}
