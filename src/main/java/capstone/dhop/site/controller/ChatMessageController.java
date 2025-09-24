package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.ChatMessageRequest;
import capstone.dhop.site.dto.response.ChatMessageResponse;
import capstone.dhop.site.service.interfaces.ChatMessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Chat Message")
@RequestMapping("/messages")
public class ChatMessageController {

    private final ChatMessageService chatMessageService;

    @PostMapping("/send")
    ResponseEntity<ChatMessageResponse> sendMessage(@RequestBody ChatMessageRequest request) {
        return ResponseEntity.ok(chatMessageService.sendMessage(request));
    }

    @GetMapping
    ResponseEntity<List<ChatMessageResponse>> getMessages(@RequestParam("conversationId") String conversationId) {
        return ResponseEntity.ok(chatMessageService.getMessages(conversationId));
    }
}
