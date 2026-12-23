package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="user_id") public Long id;
    @Column(nullable=false,length=100) public String fullName;
    @Column(nullable=false,unique=true,length=254) public String email;
    @Column(nullable=false,length=20) public String phone;
    @Column(nullable=false,unique=true,length=10) public String nationalId;
    @Column(nullable=false,length=60) public String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Role role;
    @Column(nullable=false) public LocalDateTime createdAt;
    public enum Role { OWNER, PASSENGER, OFFICER }
}
