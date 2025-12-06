package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.service.interfaces.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/messages")
@Tag(name = "Chat Message Controller")
class ChatMessageController {

    private final ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "Send message")
    ResponseEntity<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest request) {
        return ResponseEntity.status(201).body(chatService.sendMessage(request));
    }

    @GetMapping
    @Operation(summary = "Get message by conversation")
    ResponseEntity<List<ChatMessageResponse>> getMessages(@RequestParam("conversationId") String conversationId) {
        return ResponseEntity.ok(chatService.getMessages(conversationId));
    }
}
