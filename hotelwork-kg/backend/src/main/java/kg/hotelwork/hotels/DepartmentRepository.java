package kg.hotelwork.hotels;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByHotelId(Long hotelId);
    Optional<Department> findByIdAndHotelId(Long id, Long hotelId);
}
