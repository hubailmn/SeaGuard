package edu.uqu.seaguard.service;
import edu.uqu.seaguard.dto.BoatForm;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.exception.DomainException;
import edu.uqu.seaguard.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional
public class BoatService {
    private final BoatRepository boats;
    private final TripPermitRepository trips;
    private final TripPassengerRepository manifest;
    public BoatService(BoatRepository boats,TripPermitRepository trips,TripPassengerRepository manifest){this.boats=boats;this.trips=trips;this.manifest=manifest;}
    public List<Boat> list(User actor){requireOwner(actor);return boats.findByOwnerIdOrderByIdDesc(actor.id);}
    public Boat owned(User actor,long id,boolean lock){requireOwner(actor); Boat b=(lock?boats.lockById(id):boats.findById(id)).orElseThrow(DomainException::missing); if(!b.owner.id.equals(actor.id)) throw DomainException.missing();return b;}
    public Boat save(User actor,Long id,BoatForm input){
        requireOwner(actor);
        if(input.capacity()<1) throw DomainException.bad("Capacity must be positive.");
        String reg=input.registrationNo().strip().toUpperCase(Locale.ROOT);
        Boat b=id==null?new Boat():owned(actor,id,true);
        if(!reg.equals(b.registrationNo)&&boats.existsByRegistrationNo(reg))throw DomainException.bad("Registration number already exists.");
        if(id!=null){
            var related=trips.findByBoatOwnerIdOrderByIdDesc(actor.id).stream().filter(t->t.boat.id.equals(id)).toList();
            for(var t:related) if(List.of(TripPermit.Status.PENDING,TripPermit.Status.APPROVED,TripPermit.Status.ACTIVE,TripPermit.Status.OVERDUE).contains(t.permitStatus)){
                if(input.capacity()<manifest.countByTripIdAndConfirmationStatusNot(t.id,TripPassenger.Confirmation.DECLINED))throw DomainException.bad("Capacity cannot be lower than an existing manifest.");
                if(t.permitStatus!=TripPermit.Status.PENDING && (input.capacity()!=b.capacity || !reg.equals(b.registrationNo)||input.status()!=b.status))throw DomainException.bad("Boat has an approved or ongoing permit; changes are locked.");
            }
        }
        b.owner=actor;b.boatName=input.boatName().strip();b.registrationNo=reg;b.capacity=input.capacity();b.boatType=input.boatType().strip();b.status=input.status();
        return boats.save(b);
    }
    public void deactivate(User actor,long id){Boat b=owned(actor,id,true);save(actor,id,new BoatForm(b.boatName,b.registrationNo,b.capacity,b.boatType,Boat.Status.INACTIVE));}
    public static void requireOwner(User user){if(user.role!=User.Role.OWNER)throw DomainException.forbidden();}
}
