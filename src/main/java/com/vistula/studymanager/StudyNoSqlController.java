package com.vistula.studymanager;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/nosql/notes")
public class StudyNoSqlController {

    private final StudyDocRepository repository;

    public StudyNoSqlController(StudyDocRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<StudyDoc> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String tag) {

        return repository.findAllByOrderByUpdatedAtDesc().stream()
                .filter(d -> search == null || search.isBlank()
                        || d.getTitle().toLowerCase().contains(search.toLowerCase())
                        || d.getContent().toLowerCase().contains(search.toLowerCase()))
                .filter(d -> tag == null || tag.isBlank()
                        || (d.getTags() != null && d.getTags().stream()
                        .anyMatch(t -> t.equalsIgnoreCase(tag.trim()))))
                .toList();
    }

    @PostMapping
    public ResponseEntity<StudyDoc> create(@Valid @RequestBody StudyDoc doc) {
        doc.setId(null);
        if (doc.getTags() == null) doc.setTags(new ArrayList<>());
        if (doc.getReferences() == null) doc.setReferences(new ArrayList<>());
        doc.setUpdatedAt(LocalDateTime.now());

        StudyDoc saved = repository.save(doc);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public StudyDoc update(@PathVariable String id, @Valid @RequestBody StudyDoc updated) {
        StudyDoc existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found: " + id));

        existing.setTitle(updated.getTitle());
        existing.setContent(updated.getContent());
        existing.setTags(updated.getTags() != null ? updated.getTags() : new ArrayList<>());
        existing.setReferences(updated.getReferences() != null ? updated.getReferences() : new ArrayList<>());
        existing.setPinned(updated.isPinned());
        existing.setUpdatedAt(LocalDateTime.now());

        return repository.save(existing);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found: " + id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
