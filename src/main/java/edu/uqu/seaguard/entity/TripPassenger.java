package edu.uqu.seaguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="trip_passengers")
public class TripPassenger {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="manifest_id") public Long id;
    @ManyToOne(optional=false) @JoinColumn(name="trip_id") public TripPermit trip;
    @ManyToOne @JoinColumn(name="passenger_id") public User passenger;
    @Column(nullable=false,length=100) public String passengerName;
    @Column(nullable=false,length=10) public String nationalId;
    @Column(nullable=false,length=20) public String phone;
    @Column(nullable=false,length=100) public String emergencyContactName;
    @Column(nullable=false,length=20) public String emergencyContactPhone;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) public Confirmation confirmationStatus;

    public boolean canRespond() {
        return confirmationStatus == Confirmation.PENDING
                && (trip.permitStatus == TripPermit.Status.PENDING || trip.permitStatus == TripPermit.Status.APPROVED);
    }

    public enum Confirmation { PENDING, CONFIRMED, DECLINED }
}
