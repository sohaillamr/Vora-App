package com.vora.backend.controller;

import com.vora.backend.builder.ThoughtBuilder;
import com.vora.backend.domain.Edge;
import com.vora.backend.domain.Note;
import com.vora.backend.domain.Task;
import com.vora.backend.repository.EdgeRepository;
import com.vora.backend.repository.NoteRepository;
import com.vora.backend.repository.TaskRepository;
import com.vora.backend.util.TextSanitizer;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/graph")
public class GraphController {
    private static final Pattern WORD_SPLIT = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Set<String> STOP_WORDS = Set.of(
        "the", "and", "for", "with", "this", "that", "from", "have", "will", "about", "note", "task",
        "\u0645\u0646", "\u0641\u064a", "\u0639\u0644\u0649", "\u0639\u0646", "\u0627\u0644\u0649", "\u0625\u0644\u0649",
        "\u0645\u0639", "\u0647\u0630\u0627", "\u0647\u0630\u0647", "\u0630\u0644\u0643", "\u0627\u0644\u0644\u064a",
        "\u0627\u0646\u0627", "\u0627\u0646", "\u0625\u0646", "\u0648", "\u0627\u0648", "\u0623\u0648"
    );

    private final NoteRepository noteRepository;
    private final TaskRepository taskRepository;
    private final EdgeRepository edgeRepository;

    public GraphController(NoteRepository noteRepository, TaskRepository taskRepository, EdgeRepository edgeRepository) {
        this.noteRepository = noteRepository;
        this.taskRepository = taskRepository;
        this.edgeRepository = edgeRepository;
    }

    @GetMapping
    public Map<String, Object> getGraph() {
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Note> notes = loadUsableNotes();
        List<Task> tasks = loadUsableTasks();

        int noteX = 0;
        for (Note note : notes) {
            Map<String, Object> node = ThoughtBuilder.buildNode(
                "note-" + note.getId(),
                "noteNode",
                valueOrEmpty(note.getDescription()),
                note.getCategory(),
                note.getCreatedAt(),
                noteX % 800,
                (noteX / 800) * 100 + 50
            );
            nodes.add(node);
            noteX += 200;
        }

        int activeTaskX = noteX;
        int doneTaskX = 0;
        for (Task task : tasks) {
            boolean completed = task.isCompleted();
            int taskX = completed ? 920 + (doneTaskX % 360) : activeTaskX % 800;
            int taskY = completed ? (doneTaskX / 360) * 120 + 70 : (activeTaskX / 800) * 100 + 150;
            Map<String, Object> node = ThoughtBuilder.buildNode(
                "task-" + task.getId(),
                "taskNode",
                valueOrEmpty(task.getDescription()),
                completed ? "Done" : "Task",
                task.getCreatedAt(),
                taskX,
                taskY
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) node.get("data");
            data.put("completed", completed);
            data.put("zone", completed ? "done" : "active");
            nodes.add(node);

            if (completed) {
                doneTaskX += 200;
            } else {
                activeTaskX += 200;
            }
        }

        List<Edge> edges = edgeRepository.findAll();
        edges.addAll(buildRelatedNoteEdges(notes));

        Map<String, Object> graph = new HashMap<>();
        graph.put("nodes", nodes);
        graph.put("edges", edges);
        return graph;
    }

    @DeleteMapping("/notes/{id}")
    public void deleteNote(@PathVariable Long id) {
        noteRepository.deleteById(id);
    }

    private List<Note> loadUsableNotes() {
        List<Note> notes = noteRepository.findAll();
        notes.removeIf(note -> {
            if (!TextSanitizer.isUsable(note.getDescription())) {
                noteRepository.delete(note);
                return true;
            }
            note.setDescription(TextSanitizer.clean(note.getDescription()));
            return false;
        });
        return notes;
    }

    private List<Task> loadUsableTasks() {
        List<Task> tasks = taskRepository.findAll();
        tasks.removeIf(task -> {
            if (!TextSanitizer.isUsable(task.getDescription())) {
                taskRepository.delete(task);
                return true;
            }
            task.setDescription(TextSanitizer.clean(task.getDescription()));
            return false;
        });
        return tasks;
    }

    private List<Edge> buildRelatedNoteEdges(List<Note> notes) {
        List<Edge> edges = new ArrayList<>();
        int edgeCount = 1;
        for (int i = 0; i < notes.size(); i++) {
            for (int j = i + 1; j < notes.size(); j++) {
                Note first = notes.get(i);
                Note second = notes.get(j);
                String relation = relationBetween(first, second);
                if (relation != null) {
                    edges.add(new Edge("related-" + edgeCount++, "note-" + first.getId(), "note-" + second.getId(), relation));
                }
            }
        }
        return edges;
    }

    private String relationBetween(Note first, Note second) {
        String firstCategory = first.getCategory();
        String secondCategory = second.getCategory();
        if (firstCategory != null && firstCategory.equals(secondCategory) && !firstCategory.equals("Uncategorized")) {
            return firstCategory;
        }

        Set<String> firstTerms = importantTerms(first.getDescription());
        Set<String> sharedTerms = importantTerms(second.getDescription());
        sharedTerms.retainAll(firstTerms);
        if (!sharedTerms.isEmpty()) {
            return sharedTerms.stream().limit(2).collect(Collectors.joining(", "));
        }
        return null;
    }

    private Set<String> importantTerms(String text) {
        if (text == null) {
            return Set.of();
        }
        return Arrays.stream(WORD_SPLIT.split(text.toLowerCase(Locale.ROOT)))
            .map(String::trim)
            .filter(term -> term.length() > 2)
            .filter(term -> !STOP_WORDS.contains(term))
            .collect(Collectors.toSet());
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
