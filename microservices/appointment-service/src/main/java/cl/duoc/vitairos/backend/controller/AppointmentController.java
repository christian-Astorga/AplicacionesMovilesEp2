package cl.duoc.vitairos.backend.controller;

import cl.duoc.vitairos.backend.model.Appointment;
import cl.duoc.vitairos.backend.repository.AppointmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentRepository repository;

    public AppointmentController(AppointmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Appointment> findAll() {
        return repository.findAll();
    }

    @GetMapping("/user/{userId}")
    public List<Appointment> findByUser(@PathVariable Integer userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping
    public Appointment create(@RequestBody Appointment body) {
        body.setId(null);
        if (body.getCreatedAt() == null) {
            body.setCreatedAt(System.currentTimeMillis());
        }
        return repository.save(body);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> update(@PathVariable Long id, @RequestBody Appointment body) {
        return repository.findById(id)
                .map(existing -> {
                    existing.setSlot(body.getSlot());
                    existing.setReason(body.getReason());
                    existing.setStatus(body.getStatus());
                    existing.setShareContext(body.getShareContext());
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
