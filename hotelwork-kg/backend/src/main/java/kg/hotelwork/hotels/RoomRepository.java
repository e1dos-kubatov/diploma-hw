package kg.hotelwork.hotels;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByHotelIdOrderByNumber(Long hotelId);
    Optional<Room> findByIdAndHotelId(Long id, Long hotelId);
    boolean existsByHotelIdAndNumber(Long hotelId, String number);
}
