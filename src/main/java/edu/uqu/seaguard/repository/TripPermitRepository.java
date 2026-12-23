package edu.uqu.seaguard.repository;

import edu.uqu.seaguard.entity.TripPermit;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface TripPermitRepository extends JpaRepository<TripPermit,Long> {
    List<TripPermit> findByBoatOwnerIdOrderByIdDesc(Long ownerId);
    List<TripPermit> findByPermitStatusOrderByDepartureTimeAsc(TripPermit.Status status);
    List<TripPermit> findByPermitStatusInOrderByDepartureTimeAsc(Collection<TripPermit.Status> statuses);
    List<TripPermit> findByPermitStatusAndExpectedReturnTimeBefore(TripPermit.Status status, LocalDateTime now);
    boolean existsByBoatIdAndPermitStatusInAndDepartureTimeLessThanAndExpectedReturnTimeGreaterThan(Long boatId, Collection<TripPermit.Status> statuses, LocalDateTime end, LocalDateTime start);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select t from TripPermit t where t.id = :id") Optional<TripPermit> lockById(@Param("id") Long id);
}
