package cl.duoc.vitairos.backend.controller;

import cl.duoc.vitairos.backend.model.Professional;
import cl.duoc.vitairos.backend.repository.ProfessionalRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professionals")
@CrossOrigin(origins = "*")
public class ProfessionalController {

    private final ProfessionalRepository repository;

    public ProfessionalController(ProfessionalRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Professional> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Professional> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Professional create(@RequestBody Professional body) {
        body.setId(null);
        return repository.save(body);
    }
}
