package kg.hotelwork.audit;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) { this.repo = repo; }

    public void log(Long hotelId, Long userId, String action, String entity, Long entityId) {
        AuditLog l = new AuditLog();
        l.setHotelId(hotelId);
        l.setUserId(userId);
        l.setAction(action);
        l.setEntity(entity);
        l.setEntityId(entityId);
        repo.save(l);
    }
}
