package kg.hotelwork.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long hotelId;
    private Long userId;
    @Column(nullable = false)
    private String action;
    private String entity;
    private Long entityId;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
