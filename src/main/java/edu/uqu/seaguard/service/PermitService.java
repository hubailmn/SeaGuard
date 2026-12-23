package edu.uqu.seaguard.service;
import edu.uqu.seaguard.dto.PermitForm;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
@Service @Transactional
public class PermitService {
    private final TripPermitRepository trips;
    private final BoatService boats;
    private final TripPassengerRepository passengers;
    private final NotificationService notifications;
    public PermitService(TripPermitRepository trips,BoatService boats,TripPassengerRepository passengers,NotificationService notifications){this.trips=trips;this.boats=boats;this.passengers=passengers;this.notifications=notifications;}
    public static LocalDateTime now(){return LocalDateTime.now(ZoneId.of("Asia/Riyadh"));}
    public List<TripPermit> owned(User actor){BoatService.requireOwner(actor);return trips.findByBoatOwnerIdOrderByIdDesc(actor.id);}
    public TripPermit visible(User actor,long id,boolean lock){
        TripPermit t=(lock?trips.lockById(id):trips.findById(id)).orElseThrow(DomainException::missing);
        if(actor.role==User.Role.OWNER&&!t.boat.owner.id.equals(actor.id))throw DomainException.missing();
        if(actor.role==User.Role.PASSENGER&&passengers.findByTripIdAndPassengerId(id,actor.id).isEmpty())throw DomainException.missing();
        return t;
    }
    public TripPermit create(User actor,PermitForm input){
        return save(actor,null,input);
    }
    public TripPermit save(User actor,Long id,PermitForm input){
        Boat boat=boats.owned(actor,input.boatId(),true);
        if(boat.status!=Boat.Status.ACTIVE)throw DomainException.bad("Choose an active boat.");
        if(input.departureTime()==null||input.expectedReturnTime()==null||!input.departureTime().isAfter(now())||!input.expectedReturnTime().isAfter(input.departureTime()))throw DomainException.bad("Departure must be in the future and return must follow departure.");
        TripPermit t=id==null?new TripPermit():visible(actor,id,true);
        if(id!=null&&(t.permitStatus!=TripPermit.Status.PENDING||passengers.countByTripIdAndConfirmationStatusNot(id,TripPassenger.Confirmation.DECLINED)>boat.capacity))throw DomainException.bad("Permit is locked or the selected boat has insufficient capacity.");
        if(trips.findByBoatOwnerIdOrderByIdDesc(actor.id).stream().anyMatch(other->other.boat.id.equals(boat.id)&&!other.id.equals(id)&&List.of(TripPermit.Status.PENDING,TripPermit.Status.APPROVED,TripPermit.Status.ACTIVE,TripPermit.Status.OVERDUE).contains(other.permitStatus)&&other.departureTime.isBefore(input.expectedReturnTime())&&other.expectedReturnTime.isAfter(input.departureTime())))throw DomainException.bad("This boat already has an overlapping permit.");
        t.boat=boat;t.tripType=input.tripType();t.departurePort=input.departurePort().strip();t.departureTime=input.departureTime();t.expectedReturnTime=input.expectedReturnTime();t.permitStatus=TripPermit.Status.PENDING;
        var saved=trips.save(t);if(id!=null)notifications.tripEvent(saved,"Schedule updated: "+t.departurePort+", "+t.departureTime+" to "+t.expectedReturnTime+".");return saved;
    }
}
