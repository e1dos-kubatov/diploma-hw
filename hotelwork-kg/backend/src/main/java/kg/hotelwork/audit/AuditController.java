package kg.hotelwork.audit;

import kg.hotelwork.accounts.AuthUser;
import kg.hotelwork.accounts.CurrentUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    private final AuditLogRepository repo;

    public AuditController(AuditLogRepository repo) { this.repo = repo; }

    @GetMapping
    public List<AuditLog> latest() {
        AuthUser me = CurrentUser.get();
        if (!me.role().isManager()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return repo.findByHotelIdOrderByCreatedAtDesc(me.hotelId(), PageRequest.of(0, 100));
    }
}
