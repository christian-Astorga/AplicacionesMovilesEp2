package cl.duoc.vitairos.backend.controller;

import cl.duoc.vitairos.backend.model.CheckIn;
import cl.duoc.vitairos.backend.repository.CheckInRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checkins")
@CrossOrigin(origins = "*")
public class CheckInController {

    private final CheckInRepository repository;

    public CheckInController(CheckInRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<CheckIn> findAll() {
        return repository.findAll();
    }

    @GetMapping("/user/{userId}")
    public List<CheckIn> findByUser(@PathVariable Integer userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CheckIn> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CheckIn create(@RequestBody CheckIn body) {
        body.setId(null);
        if (body.getCreatedAt() == null) {
            body.setCreatedAt(System.currentTimeMillis());
        }
        return repository.save(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CheckIn> update(@PathVariable Long id, @RequestBody CheckIn body) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setMood(body.getMood());
                    existing.setCategory(body.getCategory());
                    existing.setTags(body.getTags());
                    existing.setEnergy(body.getEnergy());
                    existing.setNote(body.getNote());
                    existing.setUpdatedAt(System.currentTimeMillis());
                    return ResponseEntity.ok(repository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
