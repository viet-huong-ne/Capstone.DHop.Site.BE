package capstone.dhop.site.controller;

import static org.springframework.http.ResponseEntity.ok;

import capstone.dhop.site.dto.request.chat.ConversationRequest;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.response.chat.ConversationResponse;
import capstone.dhop.site.dto.response.chat.ConversationSearchResult;
import capstone.dhop.site.service.interfaces.ConversationService;
import io.swagger.v3.oas.annotations.Operation;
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
class ConversationController {

    private final ConversationService conversationService;

    @PostMapping("/create")
    @Operation(summary = "Create conversation between user with userUUID")
    ResponseEntity<ConversationResponse> createConversation(@RequestBody @Valid ConversationRequest request) {
        return ResponseEntity.status(201).body(conversationService.create(request));
    }

    @GetMapping("/{conversationId}")
    @Operation(summary = "Get conversation by conversationId")
    ResponseEntity<ConversationResponse> getConversation(@PathVariable String conversationId) {
        return ok(conversationService.getConversation(conversationId));
    }

    @GetMapping("/my-conversation")
    @Operation(summary = "Get current user all conversation")
    ResponseEntity<List<ConversationResponse>> getMyConversation() {
        return ok(conversationService.myConversations());
    }

    @PostMapping("/search")
    public ResponseEntity<List<ConversationSearchResult>> search(@RequestBody SearchUserRequest request) {
        return ok(conversationService.search(request));
    }

    @PostMapping("/report/{conversationId}")
    ResponseEntity<Void> report(@PathVariable String conversationId) {
        conversationService.reportConversation(conversationId);
        return ResponseEntity.noContent().build();
    }
}
