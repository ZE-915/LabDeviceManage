package org.example.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class User {
    private Integer userId;
    private String username;
    @JsonIgnore
    private String password;
    private String realName;
    private String studentNo;
    private String role;
    private String phone;
    private String email;
    private String status;
    private LocalDateTime lastLoginTime;
}
