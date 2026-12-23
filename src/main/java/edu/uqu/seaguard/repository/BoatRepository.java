package edu.uqu.seaguard.repository;

import edu.uqu.seaguard.entity.Boat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;

public interface BoatRepository extends JpaRepository<Boat,Long> {
    List<Boat> findByOwnerIdOrderByIdDesc(Long ownerId);
    boolean existsByRegistrationNo(String registrationNo);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Boat b where b.id = :id") Optional<Boat> lockById(@Param("id") Long id);
}
