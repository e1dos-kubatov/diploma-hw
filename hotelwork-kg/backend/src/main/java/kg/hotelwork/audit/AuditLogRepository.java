package kg.hotelwork.audit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByHotelIdOrderByCreatedAtDesc(Long hotelId, Pageable page);
}
