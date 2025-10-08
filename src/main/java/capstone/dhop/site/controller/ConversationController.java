package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.service.interfaces.ConversationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversation")
@Tag(name = "Conversation Controller")
public class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/create")
    ResponseEntity<ConversationResponse> createConversation(@RequestBody @Valid ConversationRequest request) {
        return ResponseEntity.ok(conversationService.create(request));
    }

    @GetMapping("/my-conversation")
    ResponseEntity<List<ConversationResponse>> getMyConversation() {
        return ResponseEntity.ok(conversationService.myConversations());
    }
}
