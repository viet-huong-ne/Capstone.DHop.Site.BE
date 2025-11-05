package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.service.interfaces.ConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversation")
@Tag(name = "Conversation Controller")
class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/create")
    @Operation(summary = "Create conversation between user with userUUID")
    ResponseEntity<ConversationResponse> createConversation(@RequestBody @Valid ConversationRequest request) {
        return ResponseEntity.ok(conversationService.create(request));
    }

    @GetMapping("/my-conversation")
    @Operation(summary = "Get current user all conversation")
    ResponseEntity<List<ConversationResponse>> getMyConversation() {
        return ResponseEntity.ok(conversationService.myConversations());
    }
}
