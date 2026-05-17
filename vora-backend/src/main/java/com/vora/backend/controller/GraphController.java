package com.vora.backend.controller;

import com.vora.backend.builder.ThoughtBuilder;
import com.vora.backend.domain.Edge;
import com.vora.backend.domain.Note;
import com.vora.backend.domain.Task;
import com.vora.backend.repository.EdgeRepository;
import com.vora.backend.repository.NoteRepository;
import com.vora.backend.repository.TaskRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/graph")
public class GraphController {
    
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
        
        int x = 0;
        for (Note note : noteRepository.findAll()) {
            nodes.add(ThoughtBuilder.buildNode("note-" + note.getId(), "noteNode", note.getContent(), x, 50));
            x += 200;
        }
        
        x = 0;
        for (Task task : taskRepository.findAll()) {
            nodes.add(ThoughtBuilder.buildNode("task-" + task.getId(), "taskNode", task.getDescription(), x, 150));
            x += 200;
        }

        List<Edge> edges = edgeRepository.findAll();

        Map<String, Object> graph = new HashMap<>();
        graph.put("nodes", nodes);
        graph.put("edges", edges);
        return graph;
    }
}