package date.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import date.model.Poll;
import date.repository.PollRepository;

@RestController
@RequestMapping("/api/polls") // Todas las URLs empezarán por /api/polls
@CrossOrigin(origins = "http://localhost:5173") // Permite que Vue (puerto 5173) nos hable
public class PollController {

    private final PollRepository pollRepository;

    // Inyección de dependencias por constructor (Best Practice)
    public PollController(PollRepository pollRepository) {
        this.pollRepository = pollRepository;
    }

    // 1. Crear una nueva encuesta (POST /api/polls)
    @PostMapping
    public ResponseEntity<Poll> createPoll(@RequestBody Poll poll) {
        // Guardamos en base de datos
        Poll savedPoll = pollRepository.save(poll);
        return ResponseEntity.ok(savedPoll);
    }

    // 2. Obtener todas las encuestas (GET /api/polls)
    @GetMapping
    public List<Poll> getAllPolls() {
        return pollRepository.findAll();
    }

    // 3. Obtener una encuesta por ID (GET /api/polls/{id})
    @GetMapping("/{id}")
    public ResponseEntity<Poll> getPollById(@PathVariable Long id) {
        Optional<Poll> poll = pollRepository.findById(id);
        
        // Si existe, devolvemos la encuesta (200 OK)
        // Si no, devolvemos un error 404 Not Found
        return poll.map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }
}