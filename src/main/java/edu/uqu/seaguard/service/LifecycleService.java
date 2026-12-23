package edu.uqu.seaguard.service;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional
public class LifecycleService {
    private final PermitService permits;private final TripPermitRepository trips;private final BoatRepository boats;private final NotificationService notifications;
    public LifecycleService(PermitService permits,TripPermitRepository trips,BoatRepository boats,NotificationService notifications){this.permits=permits;this.trips=trips;this.boats=boats;this.notifications=notifications;}
    public static void officer(User u){if(u.role!=User.Role.OFFICER)throw DomainException.forbidden();}
    public List<TripPermit> pending(User actor){officer(actor);return trips.findByPermitStatusOrderByDepartureTimeAsc(TripPermit.Status.PENDING);}
    public List<TripPermit> monitoring(User actor){officer(actor);return trips.findByPermitStatusInOrderByDepartureTimeAsc(List.of(TripPermit.Status.ACTIVE,TripPermit.Status.OVERDUE));}
    public static void transition(TripPermit t,TripPermit.Status target){
        boolean allowed=switch(t.permitStatus){case PENDING->target==TripPermit.Status.APPROVED||target==TripPermit.Status.REJECTED;case APPROVED->target==TripPermit.Status.ACTIVE;case ACTIVE->target==TripPermit.Status.COMPLETED||target==TripPermit.Status.OVERDUE;case OVERDUE->target==TripPermit.Status.COMPLETED;default->false;};
        if(!allowed)throw DomainException.bad("Invalid permit transition from "+t.permitStatus+" to "+target+".");t.permitStatus=target;
    }
    public void review(User actor,long id,boolean approve,String reason){
        officer(actor);var t=permits.visible(actor,id,true);reason=reason==null?"":reason.strip();
        if(!approve&&reason.isBlank())throw DomainException.bad("A rejection reason is required.");
        if(reason.length()>1000)throw DomainException.bad("Review reason is too long.");
        transition(t,approve?TripPermit.Status.APPROVED:TripPermit.Status.REJECTED);t.reviewedBy=actor;t.reviewReason=reason.isBlank()?null:reason;
        notifications.tripEvent(t,approve?"Approved":"Rejected. See permit details for the reason.");
    }
    public void activate(User actor,long id){
        if(actor.role==User.Role.PASSENGER)throw DomainException.forbidden();
        var t=permits.visible(actor,id,true);boats.lockById(t.boat.id).orElseThrow(DomainException::missing);
        if(t.boat.status!=Boat.Status.ACTIVE)throw DomainException.bad("Boat is not active.");
        if(trips.findByPermitStatusInOrderByDepartureTimeAsc(List.of(TripPermit.Status.ACTIVE,TripPermit.Status.OVERDUE)).stream().anyMatch(other->other.boat.id.equals(t.boat.id)&&!other.id.equals(t.id)))throw DomainException.bad("Boat already has an active trip.");
        transition(t,TripPermit.Status.ACTIVE);t.lastLat=21.62;t.lastLng=39.10;t.gpsUpdatedAt=PermitService.now();notifications.tripEvent(t,"Trip activated.");
    }
    public void complete(User actor,long id){if(actor.role==User.Role.PASSENGER)throw DomainException.forbidden();var t=permits.visible(actor,id,true);transition(t,TripPermit.Status.COMPLETED);t.actualReturnTime=PermitService.now();notifications.tripEvent(t,"Trip completed.");}
}
