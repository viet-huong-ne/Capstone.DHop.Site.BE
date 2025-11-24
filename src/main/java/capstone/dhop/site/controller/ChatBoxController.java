package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat_box.ChatBoxRequest;
import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBoxService;
import io.swagger.v3.oas.annotations.Operation;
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
    private final ChatBoxService chatBoxService;

    @PostMapping("/send")
    @Operation(summary = "Gửi tin nhắn tới ChatBox (Gemini) và nhận phản hồi, kèm gợi ý nếu phù hợp")
    public ResponseEntity<ChatBoxResponse> chat(@RequestBody ChatBoxRequest request) {
        return ResponseEntity.ok(chatBoxService.chat(request.getMessage()));
    }
}
