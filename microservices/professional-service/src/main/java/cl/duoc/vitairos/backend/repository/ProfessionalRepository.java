package cl.duoc.vitairos.backend.repository;

import cl.duoc.vitairos.backend.model.Professional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessionalRepository extends JpaRepository<Professional, Long> {
}
