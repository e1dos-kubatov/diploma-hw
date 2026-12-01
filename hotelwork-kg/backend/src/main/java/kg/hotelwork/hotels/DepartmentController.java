package kg.hotelwork.hotels;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import kg.hotelwork.accounts.AuthUser;
import kg.hotelwork.accounts.CurrentUser;
import kg.hotelwork.audit.AuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    public record CreateDepartmentRequest(@NotBlank String name) {}

    private final DepartmentRepository repo;
    private final AuditService audit;

    public DepartmentController(DepartmentRepository repo, AuditService audit) {
        this.repo = repo; this.audit = audit;
    }

    @GetMapping
    public List<Department> list() {
        return repo.findByHotelId(CurrentUser.get().hotelId());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public Department create(@Valid @RequestBody CreateDepartmentRequest r) {
        AuthUser me = CurrentUser.get();
        Department d = new Department();
        d.setHotelId(me.hotelId());
        d.setName(r.name());
        d = repo.save(d);
        audit.log(me.hotelId(), me.id(), "DEPARTMENT_CREATED", "Department", d.getId());
        return d;
    }
}
