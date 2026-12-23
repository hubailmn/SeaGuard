package edu.uqu.seaguard.repository;

import edu.uqu.seaguard.entity.TripPassenger;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface TripPassengerRepository extends JpaRepository<TripPassenger,Long> {
    List<TripPassenger> findByTripIdOrderByIdAsc(Long tripId);
    List<TripPassenger> findByPassengerIdOrderByIdDesc(Long userId);
    Optional<TripPassenger> findByTripIdAndPassengerId(Long tripId, Long userId);
    boolean existsByTripIdAndNationalId(Long tripId, String nationalId);
    long countByTripIdAndConfirmationStatusNot(Long tripId, TripPassenger.Confirmation status);
}
