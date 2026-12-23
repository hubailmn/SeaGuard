package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller @RequestMapping("/officer")
public class OfficerController {
    private final AccountService accounts;private final LifecycleService lifecycle;private final PermitService permits;private final ManifestService manifest;
    public OfficerController(AccountService accounts,LifecycleService lifecycle,PermitService permits,ManifestService manifest){this.accounts=accounts;this.lifecycle=lifecycle;this.permits=permits;this.manifest=manifest;}
    @GetMapping({"/dashboard","/pending","/monitoring"}) public String dashboard(Principal p,Model m){var u=accounts.current(p.getName());m.addAttribute("name",u.fullName);m.addAttribute("pending",lifecycle.pending(u));m.addAttribute("monitoring",lifecycle.monitoring(u));return "officer/dashboard";}
    @GetMapping("/permits/{id}") public String detail(Principal p,@PathVariable long id,Model m){var u=accounts.current(p.getName());m.addAttribute("trip",permits.visible(u,id,false));m.addAttribute("people",manifest.list(u,id));return "officer/review";}
    @PostMapping("/permits/{id}/review") public String review(Principal p,@PathVariable long id,@RequestParam boolean approve,@RequestParam(defaultValue="") String reason){lifecycle.review(accounts.current(p.getName()),id,approve,reason);return "redirect:/officer/permits/"+id;}
}
