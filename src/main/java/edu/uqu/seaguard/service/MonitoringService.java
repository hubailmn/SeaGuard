package edu.uqu.seaguard.service;
import edu.uqu.seaguard.dto.MonitoringDto.*;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
@Service @Transactional
public class MonitoringService {
    private static final List<Alert.Status> UNRESOLVED=List.of(Alert.Status.OPEN,Alert.Status.ACKNOWLEDGED);
    private final PermitService permits;private final TripPermitRepository trips;private final AlertRepository alerts;private final TripPassengerRepository passengers;private final NotificationService notifications;
    public MonitoringService(PermitService permits,TripPermitRepository trips,AlertRepository alerts,TripPassengerRepository passengers,NotificationService notifications){this.permits=permits;this.trips=trips;this.alerts=alerts;this.passengers=passengers;this.notifications=notifications;}
    public Gps gps(User actor,long id){return gps(permits.visible(actor,id,false));}
    private Gps gps(TripPermit t){return new Gps(t.id,t.permitStatus.name(),t.lastLat,t.lastLng,t.gpsUpdatedAt);}
    private static void underway(TripPermit t){if(t.permitStatus!=TripPermit.Status.ACTIVE&&t.permitStatus!=TripPermit.Status.OVERDUE)throw DomainException.bad("Trip must be active or overdue.");}
    public Gps update(User actor,long id,Coordinates c){if(actor.role==User.Role.PASSENGER)throw DomainException.forbidden();var t=permits.visible(actor,id,true);underway(t);
        if(c.latitude()==null||c.longitude()==null||!Double.isFinite(c.latitude())||!Double.isFinite(c.longitude())||Math.abs(c.latitude())>90||Math.abs(c.longitude())>180)throw DomainException.bad("Invalid GPS coordinates.");
        t.lastLat=c.latitude();t.lastLng=c.longitude();t.gpsUpdatedAt=PermitService.now();return gps(t);
    }
    private AlertView view(Alert a) {
        return new AlertView(a.id, a.trip.id, a.trip.boat.boatName, a.alertType.name(), a.alertStatus.name(),
                a.triggeredAt, a.trip.lastLat, a.trip.lastLng, a.notes, a.trip.expectedReturnTime);
    }
    private Alert open(TripPermit t,Alert.Type type,LocalDateTime time){
        if(alerts.existsByTripIdAndAlertTypeAndAlertStatusIn(t.id,type,UNRESOLVED))throw DomainException.bad("An unresolved "+type+" alert already exists.");
        var a=new Alert();a.trip=t;a.alertType=type;a.alertStatus=Alert.Status.OPEN;a.triggeredAt=time;a.notes="Simulated location at trigger: "+t.lastLat+", "+t.lastLng;
        return alerts.save(a);
    }
    public AlertView sos(User actor,long id){if(actor.role==User.Role.OFFICER)throw DomainException.forbidden();var t=permits.visible(actor,id,true);underway(t);if(actor.role==User.Role.PASSENGER&&!passengers.findByTripIdAndPassengerId(id,actor.id).filter(p->p.confirmationStatus==TripPassenger.Confirmation.CONFIRMED).isPresent())throw DomainException.forbidden();return view(open(t,Alert.Type.SOS,PermitService.now()));}
    public List<AlertView> unresolved(User actor){LifecycleService.officer(actor);return alerts.findByAlertStatusInOrderByTriggeredAtDesc(UNRESOLVED).stream().map(this::view).toList();}
    public AlertView acknowledge(User actor,long id){LifecycleService.officer(actor);var a=alerts.lockById(id).orElseThrow(DomainException::missing);if(a.alertStatus!=Alert.Status.OPEN)throw DomainException.bad("Only open alerts may be acknowledged.");a.alertStatus=Alert.Status.ACKNOWLEDGED;a.acknowledgedBy=actor;a.acknowledgedAt=PermitService.now();return view(a);}
    public AlertView resolve(User actor,long id,String notes){LifecycleService.officer(actor);var a=alerts.lockById(id).orElseThrow(DomainException::missing);if(a.alertStatus==Alert.Status.RESOLVED)throw DomainException.bad("Alert is already resolved.");if(notes!=null&&notes.length()>1000)throw DomainException.bad("Notes too long.");a.alertStatus=Alert.Status.RESOLVED;a.resolvedBy=actor;a.resolvedAt=PermitService.now();if(notes!=null&&!notes.isBlank())a.notes=notes.strip();return view(a);}
    public int detectOverdue(LocalDateTime now){int count=0;for(var candidate:trips.findByPermitStatusAndExpectedReturnTimeBefore(TripPermit.Status.ACTIVE,now)){
        var t=trips.lockById(candidate.id).orElse(null);if(t==null||t.permitStatus!=TripPermit.Status.ACTIVE||!t.expectedReturnTime.isBefore(now))continue;
        LifecycleService.transition(t,TripPermit.Status.OVERDUE);
        if(!alerts.existsByTripIdAndAlertTypeAndAlertStatusIn(t.id,Alert.Type.OVERDUE,UNRESOLVED))open(t,Alert.Type.OVERDUE,now);
        notifications.tripEvent(t,"Expected return exceeded.");count++;
    }return count;}
}
