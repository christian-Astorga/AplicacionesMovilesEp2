package cl.duoc.vitairos.backend.config;

import cl.duoc.vitairos.backend.model.Professional;
import cl.duoc.vitairos.backend.repository.ProfessionalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedProfessionals(ProfessionalRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Professional("Dra. Camila Rojas (demo)", "Psicóloga", "Estrés académico, Ansiedad",
                        "Perfil ficticio de demostración.", "Online (simulada)", "Lun a Vie · tarde"));
                repo.save(new Professional("Ps. Mateo Fuentes (demo)", "Psicólogo", "Sueño, Estrés laboral",
                        "Perfil ficticio de demostración.", "Online (simulada)", "Mar y Jue · mañana"));
                repo.save(new Professional("Valentina Soto (demo)", "Tutora de bienestar", "Hábitos, Organización, Apoyo social",
                        "Perfil ficticio de demostración.", "Online (simulada)", "Lun a Sáb · flexible"));
                repo.save(new Professional("Dr. Andrés Paredes (demo)", "Psicólogo", "Relaciones, Familia",
                        "Perfil ficticio de demostración.", "Online (simulada)", "Mié y Vie · tarde"));
            }
        };
    }
}
