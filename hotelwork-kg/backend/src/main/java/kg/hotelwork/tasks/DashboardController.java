package kg.hotelwork.tasks;

import kg.hotelwork.accounts.AuthUser;
import kg.hotelwork.accounts.CurrentUser;
import kg.hotelwork.hotels.Room;
import kg.hotelwork.hotels.RoomRepository;
import kg.hotelwork.hotels.RoomStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    public record Dashboard(Map<TaskStatus, Long> tasksByStatus, long overdueTasks,
                            Map<RoomStatus, Long> roomsByStatus) {}

    private final TaskRepository tasks;
    private final RoomRepository rooms;

    public DashboardController(TaskRepository tasks, RoomRepository rooms) {
        this.tasks = tasks; this.rooms = rooms;
    }

    @GetMapping
    public Dashboard get() {
        AuthUser me = CurrentUser.get();
        if (!me.role().isManager()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        Map<TaskStatus, Long> byTask = new EnumMap<>(TaskStatus.class);
        for (TaskStatus s : TaskStatus.values()) byTask.put(s, tasks.countByHotelIdAndStatus(me.hotelId(), s));
        Map<RoomStatus, Long> byRoom = new EnumMap<>(RoomStatus.class);
        for (RoomStatus s : RoomStatus.values()) byRoom.put(s, 0L);
        for (Room r : rooms.findByHotelIdOrderByNumber(me.hotelId())) byRoom.merge(r.getStatus(), 1L, Long::sum);
        return new Dashboard(byTask, tasks.countOverdue(me.hotelId(), Instant.now()), byRoom);
    }
}
