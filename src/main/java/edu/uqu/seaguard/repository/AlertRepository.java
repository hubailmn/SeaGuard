package edu.uqu.seaguard.repository;

import edu.uqu.seaguard.entity.Alert;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface AlertRepository extends JpaRepository<Alert,Long> {
    List<Alert> findByAlertStatusInOrderByTriggeredAtDesc(Collection<Alert.Status> statuses);
    List<Alert> findByTripIdAndAlertStatusIn(Long tripId, Collection<Alert.Status> statuses);
    boolean existsByTripIdAndAlertTypeAndAlertStatusIn(Long tripId, Alert.Type type, Collection<Alert.Status> statuses);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from Alert a where a.id = :id") Optional<Alert> lockById(@Param("id") Long id);
}
