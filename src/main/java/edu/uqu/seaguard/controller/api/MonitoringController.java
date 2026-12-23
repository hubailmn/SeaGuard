package edu.uqu.seaguard.controller.api;
import edu.uqu.seaguard.dto.MonitoringDto.*;
import edu.uqu.seaguard.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.security.Principal;
import java.util.List;
@RestController @RequestMapping("/api")
public class MonitoringController {
    private final AccountService accounts;private final MonitoringService monitoring;
    public MonitoringController(AccountService accounts,MonitoringService monitoring){this.accounts=accounts;this.monitoring=monitoring;}
    @GetMapping("/trips/{id}/gps") public Gps get(Principal p,@PathVariable long id){return monitoring.gps(accounts.current(p.getName()),id);}
    @PostMapping("/trips/{id}/gps") public Gps update(Principal p,@PathVariable long id,@Valid @RequestBody Coordinates coords){return monitoring.update(accounts.current(p.getName()),id,coords);}
    @PostMapping("/trips/{id}/sos") @ResponseStatus(HttpStatus.CREATED) public AlertView sos(Principal p,@PathVariable long id){return monitoring.sos(accounts.current(p.getName()),id);}
    @GetMapping("/alerts") public List<AlertView> alerts(Principal p){return monitoring.unresolved(accounts.current(p.getName()));}
    @PatchMapping("/alerts/{id}/acknowledge") public AlertView acknowledge(Principal p,@PathVariable long id){return monitoring.acknowledge(accounts.current(p.getName()),id);}
    @PatchMapping("/alerts/{id}/resolve") public AlertView resolve(Principal p,@PathVariable long id,@Valid @RequestBody(required=false) Resolution r){return monitoring.resolve(accounts.current(p.getName()),id,r==null?null:r.notes());}
}
