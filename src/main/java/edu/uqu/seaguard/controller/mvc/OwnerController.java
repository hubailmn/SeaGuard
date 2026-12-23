package edu.uqu.seaguard.controller.mvc;
import edu.uqu.seaguard.dto.*;
import edu.uqu.seaguard.entity.*;
import edu.uqu.seaguard.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
@Controller @RequestMapping("/owner")
public class OwnerController {
    private final AccountService accounts;private final BoatService boats;private final PermitService permits;
    public OwnerController(AccountService accounts,BoatService boats,PermitService permits){this.accounts=accounts;this.boats=boats;this.permits=permits;}
    private User user(Principal p){return accounts.current(p.getName());}
    @GetMapping({"/boats","/dashboard"}) public String dashboard(Principal p,Model m){User u=user(p);m.addAttribute("name",u.fullName);m.addAttribute("boats",boats.list(u));m.addAttribute("trips",permits.owned(u));return "owner/dashboard";}
    @GetMapping("/boats/new") public String boatNew(Model m){m.addAttribute("boatForm",new BoatForm("","",1,"",Boat.Status.ACTIVE));return "owner/boat-form";}
    @PostMapping("/boats/new") public String boatNew(Principal p,@Valid @ModelAttribute BoatForm boatForm,BindingResult result){if(result.hasErrors())return "owner/boat-form";boats.save(user(p),null,boatForm);return "redirect:/owner/dashboard";}
    @GetMapping("/boats/{id}") public String boatDetail(Principal p,@PathVariable long id,Model m){m.addAttribute("boat",boats.owned(user(p),id,false));return "owner/boat-detail";}
    @GetMapping("/boats/{id}/edit") public String boatEdit(Principal p,@PathVariable long id,Model m){Boat b=boats.owned(user(p),id,false);m.addAttribute("boatForm",new BoatForm(b.boatName,b.registrationNo,b.capacity,b.boatType,b.status));m.addAttribute("boatId",id);return "owner/boat-form";}
    @PostMapping("/boats/{id}/edit") public String boatEdit(Principal p,@PathVariable long id,@Valid @ModelAttribute BoatForm boatForm,BindingResult result,Model m){if(result.hasErrors()){m.addAttribute("boatId",id);return "owner/boat-form";}boats.save(user(p),id,boatForm);return "redirect:/owner/boats/"+id;}
    @PostMapping("/boats/{id}/deactivate") public String deactivate(Principal p,@PathVariable long id){boats.deactivate(user(p),id);return "redirect:/owner/boats/"+id;}
    @GetMapping("/permits") public String permits(Principal p,Model m){return dashboard(p,m);}
    @GetMapping("/permits/new") public String permitNew(Principal p,Model m){m.addAttribute("permitForm",new PermitForm(null,null,"",null,null));m.addAttribute("boats",boats.list(user(p)));return "owner/permit-form";}
    @PostMapping("/permits/new") public String permitNew(Principal p,@Valid @ModelAttribute PermitForm permitForm,BindingResult result,Model m){if(result.hasErrors()){m.addAttribute("boats",boats.list(user(p)));return "owner/permit-form";}var t=permits.create(user(p),permitForm);return "redirect:/owner/permits/"+t.id;}
    @GetMapping("/permits/{id}") public String permitDetail(Principal p,@PathVariable long id,Model m){m.addAttribute("trip",permits.visible(user(p),id,false));return "owner/permit-detail";}
    @GetMapping("/permits/{id}/edit") public String permitEdit(Principal p,@PathVariable long id,Model m){var u=user(p);var t=permits.visible(u,id,false);if(t.permitStatus!=TripPermit.Status.PENDING)throw edu.uqu.seaguard.exception.DomainException.bad("Permit is locked.");m.addAttribute("permitId",id);m.addAttribute("boats",boats.list(u));m.addAttribute("permitForm",new PermitForm(t.boat.id,t.tripType,t.departurePort,t.departureTime,t.expectedReturnTime));return "owner/permit-form";}
    @PostMapping("/permits/{id}/edit") public String permitEdit(Principal p,@PathVariable long id,@Valid @ModelAttribute PermitForm permitForm,BindingResult result,Model m){if(result.hasErrors()){m.addAttribute("permitId",id);m.addAttribute("boats",boats.list(user(p)));return "owner/permit-form";}permits.save(user(p),id,permitForm);return "redirect:/owner/permits/"+id;}
}
