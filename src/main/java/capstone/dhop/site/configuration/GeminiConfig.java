package capstone.dhop.site.configuration;

import com.google.genai.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {
    @Value("${google.gemini.api-key}")
    private String apiKey;
    @Bean
    public Client geminiClient() {
        if (apiKey == null || apiKey.isBlank()) {
            // fallback: đọc từ biến môi trường
            apiKey = System.getenv("GOOGLE_API_KEY");
        }

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "❌ Gemini API key is missing. Set google.gemini.api-key or GOOGLE_API_KEY environment variable."
            );
        }

        return Client.builder()
                .apiKey(apiKey)
                .build();
    }
}
