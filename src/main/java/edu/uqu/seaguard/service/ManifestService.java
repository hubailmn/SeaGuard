package edu.uqu.seaguard.service;
import edu.uqu.seaguard.dto.ManifestForm;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional
public class ManifestService {
    private final PermitService permits;private final TripPassengerRepository passengers;private final UserRepository users;private final NotificationService notifications;
    public ManifestService(PermitService permits,TripPassengerRepository passengers,UserRepository users,NotificationService notifications){this.permits=permits;this.passengers=passengers;this.users=users;this.notifications=notifications;}
    public List<TripPassenger> list(User actor,long id){permits.visible(actor,id,false);if(actor.role==User.Role.PASSENGER)return passengers.findByTripIdAndPassengerId(id,actor.id).stream().toList();return passengers.findByTripIdOrderByIdAsc(id);}
    private TripPermit editable(User actor,long id){BoatService.requireOwner(actor);var t=permits.visible(actor,id,true);if(t.permitStatus!=TripPermit.Status.PENDING)throw DomainException.bad("Only pending manifests can be changed.");return t;}
    public TripPassenger add(User actor,long id,ManifestForm f){
        TripPermit t=editable(actor,id);
        if(passengers.existsByTripIdAndNationalId(id,f.nationalId()))throw DomainException.bad("Passenger already on manifest.");
        if(passengers.countByTripIdAndConfirmationStatusNot(id,TripPassenger.Confirmation.DECLINED)>=t.boat.capacity)throw DomainException.bad("Boat capacity exceeded.");
        User linked=users.findByNationalId(f.nationalId()).filter(u->u.role==User.Role.PASSENGER).orElse(null);
        if(f.email()!=null&&!f.email().isBlank()){
            User emailUser=users.findByEmail(AccountService.email(f.email())).filter(u->u.role==User.Role.PASSENGER).orElseThrow(()->DomainException.bad("No passenger account matches that email."));
            if(!emailUser.nationalId.equals(f.nationalId()))throw DomainException.bad("Passenger email and national ID do not match.");linked=emailUser;
        }
        TripPassenger p=new TripPassenger();p.trip=t;p.passenger=linked;p.passengerName=f.passengerName().strip();p.nationalId=f.nationalId();p.phone=f.phone();p.emergencyContactName=f.emergencyContactName().strip();p.emergencyContactPhone=f.emergencyContactPhone();p.confirmationStatus=TripPassenger.Confirmation.PENDING;
        var saved=passengers.save(p);notifications.send(linked,t,"You have been invited to permit #"+id+".");return saved;
    }
    public void remove(User actor,long id,long manifestId){editable(actor,id);var p=passengers.findById(manifestId).orElseThrow(DomainException::missing);if(!p.trip.id.equals(id))throw DomainException.missing();passengers.delete(p);}
}
