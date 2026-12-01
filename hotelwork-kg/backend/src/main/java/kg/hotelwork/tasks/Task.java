package kg.hotelwork.tasks;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long hotelId;
    @Column(nullable = false)
    private String title;
    @Column(length = 2000)
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TaskType type = TaskType.GENERAL;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TaskPriority priority = TaskPriority.NORMAL;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TaskStatus status = TaskStatus.NEW;
    private Long assigneeId;
    private Long createdById;
    private Long roomId;
    private Instant dueAt;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
}
