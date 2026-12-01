package kg.hotelwork.accounts;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kg.hotelwork.audit.AuditService;
import kg.hotelwork.config.JwtService;
import kg.hotelwork.hotels.Hotel;
import kg.hotelwork.hotels.HotelRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AuthController {
    public record RegisterHotelRequest(@NotBlank String hotelName, @NotBlank String fullName,
                                       @Email @NotBlank String email, @Size(min = 8) String password) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record TokenResponse(String token, UserDto user) {}

    private final UserRepository users;
    private final HotelRepository hotels;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;

    public AuthController(UserRepository users, HotelRepository hotels, PasswordEncoder encoder,
                          JwtService jwt, AuditService audit) {
        this.users = users; this.hotels = hotels; this.encoder = encoder; this.jwt = jwt; this.audit = audit;
    }

    /** Creates a new hotel (tenant) together with its OWNER account. */
    @PostMapping("/auth/register-hotel")
    @Transactional
    public TokenResponse registerHotel(@Valid @RequestBody RegisterHotelRequest r) {
        if (users.existsByEmail(r.email().toLowerCase()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        Hotel hotel = new Hotel();
        hotel.setName(r.hotelName());
        hotel = hotels.save(hotel);
        User u = new User();
        u.setHotelId(hotel.getId());
        u.setEmail(r.email().toLowerCase());
        u.setFullName(r.fullName());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(Role.OWNER);
        u = users.save(u);
        audit.log(u.getHotelId(), u.getId(), "HOTEL_CREATED", "Hotel", hotel.getId());
        return new TokenResponse(jwt.generate(u), UserDto.of(u));
    }

    @PostMapping("/auth/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .filter(User::isActive)
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        audit.log(u.getHotelId(), u.getId(), "LOGIN", "User", u.getId());
        return new TokenResponse(jwt.generate(u), UserDto.of(u));
    }

    @GetMapping("/me")
    public UserDto me() {
        AuthUser a = CurrentUser.get();
        return users.findByIdAndHotelId(a.id(), a.hotelId()).map(UserDto::of)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
}
