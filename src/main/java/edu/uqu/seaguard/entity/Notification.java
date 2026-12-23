package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="notifications")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="notification_id") public Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_id") public User user;
    @ManyToOne(optional=false) @JoinColumn(name="trip_id") public TripPermit trip;
    @Column(nullable=false,length=500) public String message;
    @Column(nullable=false) public boolean isRead;
    @Column(nullable=false) public LocalDateTime createdAt;
}
