package kg.hotelwork.tasks;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.hotelwork.accounts.AuthUser;
import kg.hotelwork.accounts.CurrentUser;
import kg.hotelwork.accounts.UserRepository;
import kg.hotelwork.audit.AuditService;
import kg.hotelwork.hotels.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    public record CreateTaskRequest(@NotBlank String title, String description, TaskType type,
                                    TaskPriority priority, Long assigneeId, Long roomId, Instant dueAt) {}
    public record StatusRequest(@NotNull TaskStatus status) {}

    private final TaskRepository tasks;
    private final UserRepository users;
    private final RoomRepository rooms;
    private final AuditService audit;

    public TaskController(TaskRepository tasks, UserRepository users, RoomRepository rooms, AuditService audit) {
        this.tasks = tasks; this.users = users; this.rooms = rooms; this.audit = audit;
    }

    /** Managers see every task of their hotel; staff see only tasks assigned to them. */
    @GetMapping
    public List<Task> list(@RequestParam(required = false) TaskStatus status) {
        AuthUser me = CurrentUser.get();
        List<Task> all = me.role().isManager()
                ? tasks.findByHotelIdOrderByCreatedAtDesc(me.hotelId())
                : tasks.findByHotelIdAndAssigneeIdOrderByCreatedAtDesc(me.hotelId(), me.id());
        return status == null ? all : all.stream().filter(t -> t.getStatus() == status).toList();
    }

    @PostMapping
    public Task create(@Valid @RequestBody CreateTaskRequest r) {
        AuthUser me = CurrentUser.get();
        if (!me.role().isManager()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (r.assigneeId() != null && users.findByIdAndHotelId(r.assigneeId(), me.hotelId()).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown assignee");
        if (r.roomId() != null && rooms.findByIdAndHotelId(r.roomId(), me.hotelId()).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown room");
        Task t = new Task();
        t.setHotelId(me.hotelId());
        t.setTitle(r.title());
        t.setDescription(r.description());
        if (r.type() != null) t.setType(r.type());
        if (r.priority() != null) t.setPriority(r.priority());
        t.setAssigneeId(r.assigneeId());
        t.setRoomId(r.roomId());
        t.setDueAt(r.dueAt());
        t.setCreatedById(me.id());
        t = tasks.save(t);
        audit.log(me.hotelId(), me.id(), "TASK_CREATED", "Task", t.getId());
        return t;
    }

    @PatchMapping("/{id}/status")
    public Task setStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        AuthUser me = CurrentUser.get();
        Task t = tasks.findByIdAndHotelId(id, me.hotelId())      // tenant check on every access
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean assignee = me.id().equals(t.getAssigneeId());
        if (!me.role().isManager() && !assignee) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (r.status() == TaskStatus.CANCELLED && !me.role().isManager())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only managers can cancel tasks");
        t.setStatus(r.status());
        t.setUpdatedAt(Instant.now());
        t = tasks.save(t);
        audit.log(me.hotelId(), me.id(), "TASK_STATUS_" + r.status(), "Task", t.getId());
        return t;
    }
}
