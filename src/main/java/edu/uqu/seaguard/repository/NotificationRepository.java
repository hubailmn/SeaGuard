package edu.uqu.seaguard.repository;

import edu.uqu.seaguard.entity.Notification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface NotificationRepository extends JpaRepository<Notification,Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndTripIdAndMessage(Long userId, Long tripId, String message);
}
