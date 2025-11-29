package date.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonManagedReference;

// Importa todo lo de JPA
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "polls")
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    // --- NUEVO CAMPO: TIPO DE ENCUESTA ---
    // Guarda "MEDICAL", "SOCIAL" o "MEETING" en la base de datos
    @Enumerated(EnumType.STRING)
    private PollType type; 

    private String adminToken = UUID.randomUUID().toString();

    private LocalDateTime createdAt = LocalDateTime.now();

    // --- CORRECCIÓN IMPORTANTE: fetch = FetchType.EAGER ---
    // Esto obliga a Java a cargar las fechas siempre. Si lo quitas, la lista sale vacía.
    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Option> options = new ArrayList<>();

    public void addOption(Option option) {
        options.add(option);
        option.setPoll(this);
    }
}