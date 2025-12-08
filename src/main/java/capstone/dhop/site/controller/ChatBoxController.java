package capstone.dhop.site.controller;

import capstone.dhop.site.dto.request.chat_box.ChatBoxRequest;
import capstone.dhop.site.dto.response.chat_box.ChatBoxResponse;
import capstone.dhop.site.service.interfaces.ChatBotService;
import capstone.dhop.site.service.interfaces.ChatBoxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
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
    private final ChatBotService chatBotService;

    @PostMapping("/send")
    @Operation(summary = "Gửi tin nhắn tới ChatBox và nhận phản hồi, kèm gợi ý nếu phù hợp")
    public ResponseEntity<ChatBoxResponse> chat(@RequestBody ChatBoxRequest request) {
        return ResponseEntity.ok(chatBoxService.chat(request.getMessage()));
    }

    @PostMapping("/query")
    public ResponseEntity<ChatBoxResponse> query(@RequestBody Map<String, String> request) {
        String userQuery = request.get("query");
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ChatBoxResponse("error", "Truy vấn không được để trống.", null));
        }
        ChatBoxResponse response = chatBotService.chatAndSearch(userQuery);
        return ResponseEntity.ok(response);
    }
}
