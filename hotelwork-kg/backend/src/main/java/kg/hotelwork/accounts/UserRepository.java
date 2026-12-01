package kg.hotelwork.accounts;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByHotelId(Long hotelId);
    Optional<User> findByIdAndHotelId(Long id, Long hotelId);
}
