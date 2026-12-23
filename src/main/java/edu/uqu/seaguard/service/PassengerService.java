package edu.uqu.seaguard.service;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.TripPassengerRepository;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional
public class PassengerService {
    private final TripPassengerRepository passengers;private final PermitService permits;private final NotificationService notifications;
    public PassengerService(TripPassengerRepository passengers,PermitService permits,NotificationService notifications){this.passengers=passengers;this.permits=permits;this.notifications=notifications;}
    private static void passenger(User actor){if(actor.role!=User.Role.PASSENGER)throw DomainException.forbidden();}
    public List<TripPassenger> assigned(User actor){passenger(actor);return passengers.findByPassengerIdOrderByIdDesc(actor.id);}
    public TripPassenger detail(User actor,long id){passenger(actor);permits.visible(actor,id,false);return passengers.findByTripIdAndPassengerId(id,actor.id).orElseThrow(DomainException::missing);}
    public void respond(User actor,long id,boolean confirm){
        passenger(actor);var t=permits.visible(actor,id,true);var p=detail(actor,id);
        if(t.permitStatus!=TripPermit.Status.PENDING&&t.permitStatus!=TripPermit.Status.APPROVED)throw DomainException.bad("This trip no longer accepts passenger responses.");
        if(p.confirmationStatus!=TripPassenger.Confirmation.PENDING)throw DomainException.bad("Participation has already been recorded.");
        p.confirmationStatus=confirm?TripPassenger.Confirmation.CONFIRMED:TripPassenger.Confirmation.DECLINED;
        notifications.send(t.boat.owner,t,"Permit #"+id+": "+p.passengerName+(confirm?" confirmed participation.":" declined participation."));
    }
}
