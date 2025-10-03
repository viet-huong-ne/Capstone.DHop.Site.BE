package capstone.dhop.site.configuration.application;

import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import lombok.RequiredArgsConstructor;
import vn.payos.PayOS;

@EnableAsync
@Configuration
@RequiredArgsConstructor
public class ApplicationConfiguration {

    @Value("${dhop.site.payosClientId}")
    private String clientId;

    @Value("${dhop.site.payosApiKey}")
    private String apiKey;

    @Value("${dhop.site.payosCheckSum}")
    private String checkSum;

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Async-");
        executor.initialize();
        return executor;
    }

    @Bean
    public PayOS payOS() {
        return new PayOS(clientId, apiKey, checkSum);
    }
}
