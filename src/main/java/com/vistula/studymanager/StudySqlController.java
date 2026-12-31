package com.vistula.studymanager;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sql/notes")
public class StudySqlController {

    private final StudyNoteRepository repository;

    public StudySqlController(StudyNoteRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<StudyNote> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {

        return repository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(n -> search == null || search.isBlank()
                        || n.getTitle().toLowerCase().contains(search.toLowerCase())
                        || n.getContent().toLowerCase().contains(search.toLowerCase()))
                .filter(n -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || category.equalsIgnoreCase(n.getCategory()))
                .filter(n -> status == null || status.isBlank() || status.equalsIgnoreCase("ALL")
                        || status.equalsIgnoreCase(n.getStatus()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<StudyNote> create(@Valid @RequestBody StudyNote note) {
        note.setId(null);
        StudyNote saved = repository.save(note);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public StudyNote update(@PathVariable Long id, @Valid @RequestBody StudyNote updated) {
        StudyNote existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found: " + id));

        existing.setTitle(updated.getTitle());
        existing.setContent(updated.getContent());
        if (updated.getCategory() != null && !updated.getCategory().isBlank()) {
            existing.setCategory(updated.getCategory().toUpperCase());
        }
        if (updated.getStatus() != null && !updated.getStatus().isBlank()) {
            existing.setStatus(updated.getStatus().toUpperCase());
        }
        if (updated.getPriority() != null && !updated.getPriority().isBlank()) {
            existing.setPriority(updated.getPriority().toUpperCase());
        }
        return repository.save(existing);
    }

    @PatchMapping("/{id}/status")
    public StudyNote updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        StudyNote existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found: " + id));

        String newStatus = body.get("status");
        if (newStatus == null || newStatus.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        existing.setStatus(newStatus.toUpperCase());
        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found: " + id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
