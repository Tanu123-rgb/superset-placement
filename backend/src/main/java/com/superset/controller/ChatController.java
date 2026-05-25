package com.superset.controller;

import com.superset.model.ChatMessage;
import com.superset.model.Student;
import com.superset.repository.ChatMessageRepository;
import com.superset.repository.StudentRepository;
import com.superset.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/{studentId}")
    public ResponseEntity<?> sendMessage(@PathVariable Long studentId, @RequestBody Map<String, String> body) {
        String userMessage = body.get("message");
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) return ResponseEntity.notFound().build();

        Student student = studentOpt.get();

        // Save user message
        ChatMessage userMsg = new ChatMessage();
        userMsg.setStudentId(studentId);
        userMsg.setSender("student");
        userMsg.setMessage(userMessage);
        chatMessageRepository.save(userMsg);

        // Generate bot response
        String botReply = chatbotService.generateResponse(student, userMessage);

        // Save bot message
        ChatMessage botMsg = new ChatMessage();
        botMsg.setStudentId(studentId);
        botMsg.setSender("bot");
        botMsg.setMessage(botReply);
        chatMessageRepository.save(botMsg);

        return ResponseEntity.ok(Map.of("reply", botReply));
    }

    @GetMapping("/history/{studentId}")
    public List<ChatMessage> getChatHistory(@PathVariable Long studentId) {
        return chatMessageRepository.findByStudentIdOrderByTimestampAsc(studentId);
    }
}
