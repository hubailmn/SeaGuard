package edu.uqu.seaguard;
import edu.uqu.seaguard.dto.*;
import edu.uqu.seaguard.dto.MonitoringDto.Coordinates;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.repository.*;
import edu.uqu.seaguard.service.*;
import edu.uqu.seaguard.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.validation.Validator;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
@SpringBootTest(properties={"seaguard.monitor.enabled=false","spring.datasource.url=jdbc:h2:mem:seaguardtest;MODE=MySQL;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc @Transactional
class SeaGuardIntegrationTest {
 @Autowired AccountService accounts;@Autowired BoatService boats;@Autowired PermitService permits;@Autowired ManifestService manifest;
 @Autowired LifecycleService lifecycle;@Autowired MonitoringService monitoring;@Autowired PassengerService passengerService;@Autowired NotificationService notifications;
 @Autowired TripPermitRepository trips;@Autowired TripPassengerRepository people;@Autowired AlertRepository alerts;@Autowired UserRepository users;
 @Autowired MockMvc mvc;@Autowired Validator validator;@Autowired PasswordEncoder encoder;
 User owner(){return accounts.current("owner@seaguard.local");} User officer(){return accounts.current("officer@seaguard.local");} User passenger(){return accounts.current("passenger@seaguard.local");}
 Boat newBoat(int capacity){return boats.save(owner(),null,new BoatForm("Test vessel","TEST-"+capacity,capacity,"Diving",Boat.Status.ACTIVE));}
 TripPermit newPermit(int capacity){var b=newBoat(capacity);var start=PermitService.now().plusDays(7);return permits.create(owner(),new PermitForm(b.id,TripPermit.Type.DIVING,"Test port",start,start.plusHours(2)));}
 ManifestForm person(String nationalId){return new ManifestForm("Demo Person",nationalId,"0500000123","Demo Contact","0500000124","");}
 @Test void seededCredentialsAndRolePages() throws Exception {
    assertTrue(encoder.matches("Owner@123",owner().passwordHash)); assertTrue(encoder.matches("Passenger@123",passenger().passwordHash));assertTrue(encoder.matches("Officer@123",officer().passwordHash));
    mvc.perform(post("/login").with(csrf()).param("email",owner().email).param("password","Owner@123")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/dashboard"));
    mvc.perform(get("/owner/dashboard").with(user(owner().email).roles("OWNER"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Your boats")));
    mvc.perform(get("/passenger/dashboard").with(user(passenger().email).roles("PASSENGER"))).andExpect(status().isOk());
    mvc.perform(get("/officer/dashboard").with(user(officer().email).roles("OFFICER"))).andExpect(status().isOk());
    mvc.perform(get("/register")).andExpect(status().isOk());
 }
 @Test void permitManifestApprovalAndNotifications(){
    var t=newPermit(2);var p=manifest.add(owner(),t.id,new ManifestForm(passenger().fullName,passenger().nationalId,passenger().phone,"Demo Contact","0500000124",passenger().email));
    assertEquals(passenger().id,p.passenger.id);passengerService.respond(passenger(),t.id,true); lifecycle.review(officer(),t.id,true,"");
    assertEquals(TripPermit.Status.APPROVED,trips.findById(t.id).orElseThrow().permitStatus);assertEquals(officer().id,t.reviewedBy.id);
    assertEquals(TripPassenger.Confirmation.CONFIRMED,people.findById(p.id).orElseThrow().confirmationStatus);
    assertTrue(notifications.list(passenger()).stream().anyMatch(n->n.trip.id.equals(t.id)&&n.message.contains("Approved")));
    assertThrows(DomainException.class,()->manifest.remove(owner(),t.id,p.id));
 }
 @Test void capacityAndDuplicateProtection(){var t=newPermit(1);manifest.add(owner(),t.id,person("1000000991"));assertThrows(DomainException.class,()->manifest.add(owner(),t.id,person("1000000991")));assertThrows(DomainException.class,()->manifest.add(owner(),t.id,person("1000000992")));assertEquals(1,people.findByTripIdOrderByIdAsc(t.id).size());}
 @Test void overdueAndSosIdempotence(){var t=newPermit(3);lifecycle.review(officer(),t.id,true,"");lifecycle.activate(owner(),t.id);monitoring.update(owner(),t.id,new Coordinates(21.42,39.82));assertThrows(DomainException.class,()->monitoring.sos(officer(),t.id));var a=monitoring.sos(owner(),t.id);assertThrows(DomainException.class,()->monitoring.sos(owner(),t.id));
    var future=t.expectedReturnTime.plusMinutes(1); assertTrue(monitoring.detectOverdue(future)>=1);assertEquals(0,monitoring.detectOverdue(future));assertEquals(TripPermit.Status.OVERDUE,t.permitStatus);
    monitoring.acknowledge(officer(),a.alertId());monitoring.resolve(officer(),a.alertId(),"Handled");assertEquals(Alert.Status.RESOLVED,alerts.findById(a.alertId()).orElseThrow().alertStatus);lifecycle.complete(owner(),t.id);assertNotNull(t.actualReturnTime);
 }
 @Test void validationAndAuthorization() throws Exception {
    assertFalse(validator.validate(new BoatForm("Boat","REG-1",0,"Diving",Boat.Status.ACTIVE)).isEmpty());
    assertFalse(validator.validate(new ManifestForm("","x","bad","","x","")).isEmpty());
    assertFalse(validator.validate(new Coordinates(91.0,181.0)).isEmpty());
    var b=newBoat(4);var now=PermitService.now();
    assertThrows(DomainException.class,()->permits.create(owner(),new PermitForm(b.id,TripPermit.Type.FISHING,"Port",now.plusHours(2),now.plusHours(1))));
    assertThrows(DomainException.class,()->permits.create(owner(),new PermitForm(b.id,TripPermit.Type.FISHING,"Port",now.minusHours(2),now.plusHours(1))));
    assertThrows(DomainException.class,()->accounts.register(new Registration("Test","test@example.org","0500000100","1000000999","Password@1",User.Role.OFFICER)));
    mvc.perform(post("/officer/permits/1/review").with(user(passenger().email).roles("PASSENGER")).with(csrf()).param("approve","true")).andExpect(status().isForbidden());
    mvc.perform(get("/api/alerts").with(user(officer().email).roles("OFFICER"))).andExpect(status().isOk());
    mvc.perform(post("/api/trips/3/gps").with(user(passenger().email).roles("PASSENGER")).with(csrf()).contentType("application/json").content("{\"latitude\":21,\"longitude\":39}")).andExpect(status().isForbidden());
    User outsider=accounts.register(new Registration("Other Owner","other@example.org","0500000111","1000000998","Password@1",User.Role.OWNER));
    mvc.perform(post("/api/trips/3/gps").with(user(outsider.email).roles("OWNER")).with(csrf()).contentType("application/json").content("{\"latitude\":21,\"longitude\":39}")).andExpect(status().isNotFound());
    mvc.perform(get("/owner/permits/1").with(user(outsider.email).roles("OWNER"))).andExpect(status().isNotFound());
 }
 @Test void visibleWorkflowAndForms() throws Exception {
    mvc.perform(get("/owner/boats/new").with(user(owner().email).roles("OWNER"))).andExpect(status().isOk());
    mvc.perform(get("/owner/permits/new").with(user(owner().email).roles("OWNER"))).andExpect(status().isOk());
    mvc.perform(get("/owner/permits/1/manifest").with(user(owner().email).roles("OWNER"))).andExpect(status().isOk());
    mvc.perform(get("/officer/permits/1").with(user(officer().email).roles("OFFICER"))).andExpect(status().isOk());
    mvc.perform(post("/officer/permits/1/review").with(user(officer().email).roles("OFFICER")).with(csrf()).param("approve","true")).andExpect(status().is3xxRedirection());
    mvc.perform(get("/officer/permits/1").with(user(officer().email).roles("OFFICER"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("APPROVED")));
    mvc.perform(get("/passenger/trips/1").with(user(passenger().email).roles("PASSENGER"))).andExpect(status().isOk());
    mvc.perform(get("/notifications").with(user(passenger().email).roles("PASSENGER"))).andExpect(status().isOk());
 }
}
