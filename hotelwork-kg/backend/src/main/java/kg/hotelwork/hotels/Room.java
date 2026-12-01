package kg.hotelwork.hotels;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"hotelId", "number"}))
@Getter @Setter @NoArgsConstructor
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long hotelId;
    @Column(nullable = false)
    private String number;
    private Integer floor;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private RoomStatus status = RoomStatus.CLEAN;
}
