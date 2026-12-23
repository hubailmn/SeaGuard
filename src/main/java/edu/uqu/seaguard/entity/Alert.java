package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="alerts")
public class Alert {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="alert_id") public Long id;
    @ManyToOne(optional=false) @JoinColumn(name="trip_id") public TripPermit trip;
    @ManyToOne @JoinColumn(name="resolved_by") public User resolvedBy;
    @ManyToOne @JoinColumn(name="acknowledged_by") public User acknowledgedBy;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Type alertType;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Status alertStatus;
    @Column(nullable=false) public LocalDateTime triggeredAt;
    public LocalDateTime acknowledgedAt;
    public LocalDateTime resolvedAt;
    @Column(length=1000) public String notes;
    public enum Type { OVERDUE, SOS }
    public enum Status { OPEN, ACKNOWLEDGED, RESOLVED }
}
