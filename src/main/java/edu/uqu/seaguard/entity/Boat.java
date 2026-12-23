package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="boats")
public class Boat {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="boat_id") public Long id;
    @ManyToOne(optional=false) @JoinColumn(name="owner_id") public User owner;
    @Column(nullable=false,length=80) public String boatName;
    @Column(nullable=false,unique=true,length=30) public String registrationNo;
    @Column(nullable=false) public int capacity;
    @Column(nullable=false,length=50) public String boatType;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Status status;
    public enum Status { ACTIVE, INACTIVE, MAINTENANCE }
}
