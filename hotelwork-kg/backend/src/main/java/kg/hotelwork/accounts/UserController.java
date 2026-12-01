package kg.hotelwork.accounts;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kg.hotelwork.audit.AuditService;
import kg.hotelwork.hotels.DepartmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    public record CreateUserRequest(@Email @NotBlank String email, @NotBlank String fullName,
                                    @Size(min = 8) String password, @NotNull Role role, Long departmentId) {}

    private final UserRepository users;
    private final DepartmentRepository departments;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public UserController(UserRepository users, DepartmentRepository departments,
                          PasswordEncoder encoder, AuditService audit) {
        this.users = users; this.departments = departments; this.encoder = encoder; this.audit = audit;
    }

    @GetMapping
    public List<UserDto> list() {
        AuthUser me = CurrentUser.get();
        if (!me.role().isManager()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return users.findByHotelId(me.hotelId()).stream().map(UserDto::of).toList();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public UserDto create(@Valid @RequestBody CreateUserRequest r) {
        AuthUser me = CurrentUser.get();
        if (r.role() == Role.SUPER_ADMIN || r.role() == Role.OWNER)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Role cannot be assigned here");
        if (users.existsByEmail(r.email().toLowerCase()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        if (r.departmentId() != null && departments.findByIdAndHotelId(r.departmentId(), me.hotelId()).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown department");
        User u = new User();
        u.setHotelId(me.hotelId());           // tenant is taken from the token, never from the request
        u.setEmail(r.email().toLowerCase());
        u.setFullName(r.fullName());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(r.role());
        u.setDepartmentId(r.departmentId());
        u = users.save(u);
        audit.log(me.hotelId(), me.id(), "USER_CREATED", "User", u.getId());
        return UserDto.of(u);
    }
}
