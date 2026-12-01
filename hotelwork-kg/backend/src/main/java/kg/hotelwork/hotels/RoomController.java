package kg.hotelwork.hotels;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.hotelwork.accounts.AuthUser;
import kg.hotelwork.accounts.CurrentUser;
import kg.hotelwork.accounts.Role;
import kg.hotelwork.audit.AuditService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    public record CreateRoomRequest(@NotBlank String number, Integer floor) {}
    public record StatusRequest(@NotNull RoomStatus status) {}

    private final RoomRepository rooms;
    private final AuditService audit;

    public RoomController(RoomRepository rooms, AuditService audit) {
        this.rooms = rooms; this.audit = audit;
    }

    @GetMapping
    public List<Room> list() {
        return rooms.findByHotelIdOrderByNumber(CurrentUser.get().hotelId());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public Room create(@Valid @RequestBody CreateRoomRequest r) {
        AuthUser me = CurrentUser.get();
        if (rooms.existsByHotelIdAndNumber(me.hotelId(), r.number()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room number already exists");
        Room room = new Room();
        room.setHotelId(me.hotelId());
        room.setNumber(r.number());
        room.setFloor(r.floor());
        room = rooms.save(room);
        audit.log(me.hotelId(), me.id(), "ROOM_CREATED", "Room", room.getId());
        return room;
    }

    @PatchMapping("/{id}/status")
    public Room setStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        AuthUser me = CurrentUser.get();
        if (!me.role().isManager() && me.role() != Role.HOUSEKEEPER)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Room room = rooms.findByIdAndHotelId(id, me.hotelId())   // tenant check on every access
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        room.setStatus(r.status());
        room = rooms.save(room);
        audit.log(me.hotelId(), me.id(), "ROOM_STATUS_" + r.status(), "Room", room.getId());
        return room;
    }
}
