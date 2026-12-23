package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller
public class LifecycleController {
    private final AccountService accounts;private final LifecycleService lifecycle;
    public LifecycleController(AccountService accounts,LifecycleService lifecycle){this.accounts=accounts;this.lifecycle=lifecycle;}
    @PostMapping({"/owner/permits/{id}/activate","/officer/permits/{id}/activate"}) public String activate(Principal p,@PathVariable long id){var u=accounts.current(p.getName());lifecycle.activate(u,id);return redirect(u.role.name(),id);}
    @PostMapping({"/owner/permits/{id}/complete","/officer/permits/{id}/complete"}) public String complete(Principal p,@PathVariable long id){var u=accounts.current(p.getName());lifecycle.complete(u,id);return redirect(u.role.name(),id);}
    private String redirect(String role,long id){return "redirect:/"+role.toLowerCase(java.util.Locale.ROOT)+"/permits/"+id;}
}
