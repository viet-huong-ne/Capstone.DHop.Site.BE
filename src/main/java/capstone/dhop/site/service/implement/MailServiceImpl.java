package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.EmailRequest;
import capstone.dhop.site.service.interfaces.MailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Mail Service")
public class MailServiceImpl implements MailService {

    private final TemplateEngine templateEngine;
    private final JavaMailSender mailSender;

    @Async
    @Override
    public CompletableFuture<Boolean> sendEmail(EmailRequest request) {
        return CompletableFuture.supplyAsync(
                () -> {
                    try {
                        Context context = new Context();
                        if (request.getVariables() != null) {
                            request.getVariables().forEach(context::setVariable);
                        }

                        String body = templateEngine.process(request.getTemplate(), context);

                        MimeMessage mimeMessage = mailSender.createMimeMessage();
                        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
                        helper.setTo(request.getTo());
                        helper.setSubject(request.getSubject());
                        helper.setText(body, true);

                        mailSender.send(mimeMessage);

                        return true;
                    } catch (Exception e) {
                        log.error("Lỗi khi gửi email tới {}", request.getTo(), e);
                        return false;
                    }
                });
    }
}
