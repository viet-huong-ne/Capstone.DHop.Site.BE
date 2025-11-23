package capstone.dhop.site.dto.response.chat_box;

import lombok.Data;

import java.util.List;

@Data
public class OpenAIChatResponse {
    private List<Choice> choices;

    @Data
    public static class Choice {
        private Message message;
    }

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}

