package kg.hotelwork.tasks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByHotelIdOrderByCreatedAtDesc(Long hotelId);
    List<Task> findByHotelIdAndAssigneeIdOrderByCreatedAtDesc(Long hotelId, Long assigneeId);
    Optional<Task> findByIdAndHotelId(Long id, Long hotelId);
    long countByHotelIdAndStatus(Long hotelId, TaskStatus status);

    @Query("select count(t) from Task t where t.hotelId = :hotelId and t.dueAt < :now "
         + "and t.status in (kg.hotelwork.tasks.TaskStatus.NEW, kg.hotelwork.tasks.TaskStatus.IN_PROGRESS)")
    long countOverdue(Long hotelId, Instant now);
}
