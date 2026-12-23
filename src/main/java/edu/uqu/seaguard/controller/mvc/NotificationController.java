package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller
public class NotificationController {
    private final AccountService accounts;private final NotificationService notifications;
    public NotificationController(AccountService accounts,NotificationService notifications){this.accounts=accounts;this.notifications=notifications;}
    @GetMapping("/notifications") public String list(Principal p,Model m){m.addAttribute("notifications",notifications.list(accounts.current(p.getName())));return "notifications";}
    @PostMapping("/notifications/{id}/read") public String read(Principal p,@PathVariable long id){notifications.read(accounts.current(p.getName()),id);return "redirect:/notifications";}
    @PostMapping("/notifications/read-all") public String readAll(Principal p){notifications.readAll(accounts.current(p.getName()));return "redirect:/notifications";}
}
