package cl.duoc.vitairos.backend.repository;

import cl.duoc.vitairos.backend.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    List<CheckIn> findByUserIdOrderByCreatedAtDesc(Integer userId);
}
