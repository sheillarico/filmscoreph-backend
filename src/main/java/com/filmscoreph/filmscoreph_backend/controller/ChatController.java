package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.dto.ChatRequest;
import com.filmscoreph.filmscoreph_backend.service.GeminiChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final int MAX_PER_MINUTE = 10;
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();
    private final GeminiChatService chatService;

    public ChatController(GeminiChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@Valid @RequestBody ChatRequest req,
                                                    HttpServletRequest http) {
        if (isRateLimited(http.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Too many messages. Please wait a moment."));
        }
        try {
            return ResponseEntity.ok(Map.of("reply", chatService.ask(req.message(), req.history())));
        } catch (Exception e) {
            e.printStackTrace(); // shows the real error in the IntelliJ console while testing
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Assistant unavailable"));
        }
    }

    private boolean isRateLimited(String ip) {
        long now = System.currentTimeMillis();
        if (hits.size() > 10_000) hits.clear(); // crude memory guard
        Deque<Long> q = hits.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > 60_000) q.pollFirst();
            if (q.size() >= MAX_PER_MINUTE) return true;
            q.addLast(now);
            return false;
        }
    }
}