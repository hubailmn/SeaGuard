package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.dto.Registration;
import edu.uqu.seaguard.service.AccountService;
import edu.uqu.seaguard.exception.DomainException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller
public class AuthController {
    private final AccountService accounts;
    public AuthController(AccountService accounts) { this.accounts=accounts; }
    @GetMapping("/") public String home() { return "home"; }
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/register") public String register(Model model) { model.addAttribute("registration",new Registration("","","","","",null)); return "register"; }
    @PostMapping("/register") public String register(@Valid @ModelAttribute Registration registration, BindingResult errors, Model model) {
        if(errors.hasErrors()) return "register";
        try { accounts.register(registration); return "redirect:/login?registered"; }
        catch(DomainException e) { model.addAttribute("message",e.getMessage()); return "register"; }
    }
    @GetMapping("/dashboard") public String dashboard(Principal principal) { return "redirect:/"+accounts.current(principal.getName()).role.name().toLowerCase(java.util.Locale.ROOT)+"/dashboard"; }
}
