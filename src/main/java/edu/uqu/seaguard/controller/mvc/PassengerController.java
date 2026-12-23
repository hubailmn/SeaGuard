package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller @RequestMapping("/passenger")
public class PassengerController {
    private final AccountService accounts;private final PassengerService passengers;private final NotificationService notifications;
    public PassengerController(AccountService accounts,PassengerService passengers,NotificationService notifications){this.accounts=accounts;this.passengers=passengers;this.notifications=notifications;}
    @GetMapping({"/dashboard","/trips"}) public String dashboard(Principal p,Model m){var u=accounts.current(p.getName());m.addAttribute("name",u.fullName);m.addAttribute("assigned",passengers.assigned(u));m.addAttribute("notifications",notifications.list(u));return "passenger/dashboard";}
    @GetMapping("/trips/{id}") public String detail(Principal p,@PathVariable long id,Model m){var a=passengers.detail(accounts.current(p.getName()),id);m.addAttribute("assignment",a);m.addAttribute("trip",a.trip);return "passenger/trip";}
    @PostMapping("/trips/{id}/respond") public String respond(Principal p,@PathVariable long id,@RequestParam boolean confirm){passengers.respond(accounts.current(p.getName()),id,confirm);return "redirect:/passenger/trips/"+id;}
}
