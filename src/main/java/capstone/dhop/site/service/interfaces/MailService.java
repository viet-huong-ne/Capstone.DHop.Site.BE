package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.auth.EmailRequest;
import java.util.concurrent.CompletableFuture;

public interface MailService {

    CompletableFuture<Boolean> sendEmail(EmailRequest request);
}
