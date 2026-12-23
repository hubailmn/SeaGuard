package edu.uqu.seaguard;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.service.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.dto.ManifestForm;
import edu.uqu.seaguard.exception.DomainException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class DomainUnitTest {
 @Test void stateMachine(){TripPermit t=new TripPermit();t.permitStatus=TripPermit.Status.PENDING;LifecycleService.transition(t,TripPermit.Status.APPROVED);LifecycleService.transition(t,TripPermit.Status.ACTIVE);LifecycleService.transition(t,TripPermit.Status.OVERDUE);LifecycleService.transition(t,TripPermit.Status.COMPLETED);assertThrows(DomainException.class,()->LifecycleService.transition(t,TripPermit.Status.ACTIVE));}
 @Test void capacityEnforcedBeforeInsert(){PermitService permits=mock(PermitService.class);TripPassengerRepository people=mock(TripPassengerRepository.class);UserRepository users=mock(UserRepository.class);NotificationService notifications=mock(NotificationService.class);User owner=new User();owner.role=User.Role.OWNER;TripPermit t=new TripPermit();t.permitStatus=TripPermit.Status.PENDING;t.boat=new Boat();t.boat.capacity=1;when(permits.visible(owner,1,true)).thenReturn(t);when(people.countByTripIdAndConfirmationStatusNot(1L,TripPassenger.Confirmation.DECLINED)).thenReturn(1L);var service=new ManifestService(permits,people,users,notifications);var f=new ManifestForm("Test","1000000999","0500001234","Contact","0500001235","");assertThrows(DomainException.class,()->service.add(owner,1,f));verify(people,never()).save(any());}
}
