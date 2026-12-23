package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="trip_permits")
public class TripPermit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="trip_id") public Long id;
    @ManyToOne(optional=false) @JoinColumn(name="boat_id") public Boat boat;
    @ManyToOne @JoinColumn(name="reviewed_by") public User reviewedBy;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Type tripType;
    @Column(nullable=false,length=100) public String departurePort;
    @Column(nullable=false) public LocalDateTime departureTime;
    @Column(nullable=false) public LocalDateTime expectedReturnTime;
    public LocalDateTime actualReturnTime;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Status permitStatus;
    @Column(length=1000) public String reviewReason;
    public Double lastLat;
    public Double lastLng;
    public LocalDateTime gpsUpdatedAt;
    public enum Type { FISHING, DIVING, RECREATIONAL }
    public enum Status { PENDING, APPROVED, REJECTED, ACTIVE, COMPLETED, OVERDUE }
}
