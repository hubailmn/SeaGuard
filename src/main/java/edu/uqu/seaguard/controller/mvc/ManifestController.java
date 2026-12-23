package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.dto.ManifestForm;
import edu.uqu.seaguard.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller @RequestMapping("/owner/permits/{id}/manifest")
public class ManifestController {
    private final AccountService accounts; private final ManifestService manifest; private final PermitService permits;
    public ManifestController(AccountService accounts,ManifestService manifest,PermitService permits){this.accounts=accounts;this.manifest=manifest;this.permits=permits;}
    @GetMapping public String list(Principal p,@PathVariable long id,Model m){m.addAttribute("manifestForm",new ManifestForm("","","","","",""));return details(p,id,m);}
    private String details(Principal p,long id,Model m){var u=accounts.current(p.getName());m.addAttribute("trip",permits.visible(u,id,false));m.addAttribute("people",manifest.list(u,id));return "owner/manifest";}
    @PostMapping public String add(Principal p,@PathVariable long id,@Valid @ModelAttribute ManifestForm manifestForm,BindingResult errors,Model m){
        if(errors.hasErrors()) return details(p,id,m);manifest.add(accounts.current(p.getName()),id,manifestForm);return "redirect:/owner/permits/"+id+"/manifest";
    }
    @PostMapping("/{mid}/remove") public String remove(Principal p,@PathVariable long id,@PathVariable long mid){manifest.remove(accounts.current(p.getName()),id,mid);return "redirect:/owner/permits/"+id+"/manifest";}
}
