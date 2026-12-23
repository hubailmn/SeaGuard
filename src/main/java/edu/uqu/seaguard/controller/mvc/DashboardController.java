package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller
public class DashboardController {
    private final AccountService accounts;
    public DashboardController(AccountService accounts) {this.accounts=accounts;}
    @GetMapping({"/owner/dashboard","/passenger/dashboard","/officer/dashboard"})
    public String dashboard(Principal principal, Model model) {
        var user=accounts.current(principal.getName()); model.addAttribute("name",user.fullName); model.addAttribute("role",user.role.name()); return "dashboard";
    }
}
