package com.vistula.studymanager;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StudyNoteRepository noteRepository;
    private final StudyDocRepository docRepository;

    public StatsController(StudyNoteRepository noteRepository, StudyDocRepository docRepository) {
        this.noteRepository = noteRepository;
        this.docRepository = docRepository;
    }

    @GetMapping
    public Map<String, Object> getStats() {
        List<StudyNote> notes = noteRepository.findAll();
        List<StudyDoc> docs = docRepository.findAll();

        long activeCount = notes.stream().filter(n -> "ACTIVE".equalsIgnoreCase(n.getStatus())).count();
        long pinnedCount = notes.stream().filter(n -> "PINNED".equalsIgnoreCase(n.getStatus())).count();
        long archivedCount = notes.stream().filter(n -> "ARCHIVED".equalsIgnoreCase(n.getStatus())).count();

        Map<String, Long> byCategory = new LinkedHashMap<>();
        byCategory.put("JAVA", notes.stream().filter(n -> "JAVA".equalsIgnoreCase(n.getCategory())).count());
        byCategory.put("DATABASES", notes.stream().filter(n -> "DATABASES".equalsIgnoreCase(n.getCategory())).count());
        byCategory.put("ALGORITHMS", notes.stream().filter(n -> "ALGORITHMS".equalsIgnoreCase(n.getCategory())).count());
        byCategory.put("GENERAL", notes.stream().filter(n -> "GENERAL".equalsIgnoreCase(n.getCategory())).count());

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("sqlTotal", notes.size());
        stats.put("nosqlTotal", docs.size());
        stats.put("activeCount", activeCount);
        stats.put("pinnedCount", pinnedCount);
        stats.put("archivedCount", archivedCount);
        stats.put("byCategory", byCategory);
        return stats;
    }
}
