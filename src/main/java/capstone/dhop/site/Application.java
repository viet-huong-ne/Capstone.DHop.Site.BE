package capstone.dhop.site;

import capstone.dhop.site.util.DateTimeUtils;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties
public class Application {

    @PostConstruct
    void started() {
        DateTimeUtils.setDefaultJvmTimeZone();
        log.info(
                "Default JVM timezone set to {}",
                java.util.TimeZone.getDefault().getID());
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        log.info("Application started successfully at {}", DateTimeUtils.formatNow());
    }
}
