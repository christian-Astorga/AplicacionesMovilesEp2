package cl.duoc.vitairos.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "professionals")
public class Professional {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String role;
    private String specialties;
    private String bio;
    private String modality;
    private String availability;

    public Professional() {}

    public Professional(String name, String role, String specialties, String bio, String modality, String availability) {
        this.name = name;
        this.role = role;
        this.specialties = specialties;
        this.bio = bio;
        this.modality = modality;
        this.availability = availability;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getSpecialties() { return specialties; }
    public void setSpecialties(String specialties) { this.specialties = specialties; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getModality() { return modality; }
    public void setModality(String modality) { this.modality = modality; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }
}
