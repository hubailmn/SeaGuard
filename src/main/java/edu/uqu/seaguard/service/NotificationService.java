package edu.uqu.seaguard.service;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.exception.DomainException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional
public class NotificationService {
    private final NotificationRepository notifications;private final TripPassengerRepository passengers;
    public NotificationService(NotificationRepository notifications,TripPassengerRepository passengers){this.notifications=notifications;this.passengers=passengers;}
    public void send(User user,TripPermit trip,String message){
        if(user==null||notifications.existsByUserIdAndTripIdAndMessage(user.id,trip.id,message))return;
        Notification n=new Notification();n.user=user;n.trip=trip;n.message=message;n.createdAt=PermitService.now();notifications.save(n);
    }
    public void tripEvent(TripPermit trip,String event){String msg="Permit #"+trip.id+": "+event;send(trip.boat.owner,trip,msg);for(var p:passengers.findByTripIdOrderByIdAsc(trip.id))send(p.passenger,trip,msg);}
    public List<Notification> list(User user){return notifications.findByUserIdOrderByCreatedAtDesc(user.id);}
    public void read(User user,long id){var n=notifications.findById(id).orElseThrow(DomainException::missing);if(!n.user.id.equals(user.id))throw DomainException.missing();n.isRead=true;}
    public void readAll(User user){for(var n:list(user))n.isRead=true;}
}
