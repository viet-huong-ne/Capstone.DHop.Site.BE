package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat_box.ChatBoxRequest;
import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBotService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat-box")
@Tag(name = "Chat Box Controller")
public class ChatBoxController {
    private final ChatBotService chatBotService;

    @PostMapping("/query")
    public ResponseEntity<ChatBoxResponse> query(@RequestBody ChatBoxRequest request) {
        if (request == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ChatBoxResponse("error", "Truy vấn không được để trống.", null));
        }
        ChatBoxResponse response = chatBotService.chatAndSearch(request.getMessage());
        return ResponseEntity.ok(response);
    }
}
