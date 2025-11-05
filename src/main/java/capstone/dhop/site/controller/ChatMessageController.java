package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat.ChatMessageRequest;
import capstone.dhop.site.dto.response.chat.ChatMessageResponse;
import capstone.dhop.site.service.interfaces.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/messages")
@Tag(name = "Chat Message Controller")
class ChatMessageController {

    private final ChatService chatService;

    @PostMapping("/send")
    @Operation(summary = "Send message")
    ResponseEntity<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest request) {
        return ResponseEntity.ok(chatService.sendMessage(request));
    }

    @GetMapping
    @Operation(summary = "Get message by conversation")
    ResponseEntity<List<ChatMessageResponse>> getMessages(@RequestParam("conversationId") String conversationId) {
        return ResponseEntity.ok(chatService.getMessages(conversationId));
    }
}
