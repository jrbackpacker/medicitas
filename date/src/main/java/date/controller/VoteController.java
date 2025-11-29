package date.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import date.model.Option;
import date.model.Vote;
import date.repository.OptionRepository;
import date.repository.VoteRepository;
import lombok.Data;

@RestController
@RequestMapping("/api/votes")
@CrossOrigin(origins = "http://localhost:5173")
public class VoteController {

    private final VoteRepository voteRepository;
    private final OptionRepository optionRepository; // Necesitamos buscar las opciones

    // Constructor para inyectar repositorios (crea OptionRepository si no existe, ver nota abajo*)
    public VoteController(VoteRepository voteRepository, OptionRepository optionRepository) {
        this.voteRepository = voteRepository;
        this.optionRepository = optionRepository;
    }

    @PostMapping
    public ResponseEntity<?> castVote(@RequestBody VoteRequest request) {
        // En medicina solo se reserva UN hueco a la vez, cogemos el primero de la lista
        Long slotId = request.getOptionIds().get(0);

        // 1. REGLA DE ORO: ¿Está libre?
        if (voteRepository.existsByOptionId(slotId)) {
            return ResponseEntity.status(409).body("¡Ese hueco ya está ocupado!");
        }

        Option option = optionRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Hueco no encontrado"));

        Vote vote = new Vote();
        vote.setUserName(request.getUserName()); // Nombre del Paciente
        vote.setOption(option);
        
        voteRepository.save(vote);
        
        return ResponseEntity.ok().build();
    }
    // Clase auxiliar para recibir el JSON de Vue
    @Data
    static class VoteRequest {
        private String userName;
        private List<Long> optionIds;
    }
}