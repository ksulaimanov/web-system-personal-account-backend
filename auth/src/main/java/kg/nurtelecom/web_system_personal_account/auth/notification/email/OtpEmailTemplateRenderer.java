package kg.nurtelecom.web_system_personal_account.auth.notification.email;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Component
@RequiredArgsConstructor
public class OtpEmailTemplateRenderer {

    private final SpringTemplateEngine templateEngine;

    public String renderHtml(String userName, String code) {
        Context context = new Context();
        context.setVariable("userName", userName);
        context.setVariable("code", code);
        context.setVariable("supportEmail", "support@your-domain.kg");
        context.setVariable("productName", "WSPA");

        return templateEngine.process("otp-code", context);
    }

    public String renderText(String userName, String code) {
        return """
                Здравствуйте, %s!

                Ваш код подтверждения: %s

                Если вы не запрашивали этот код, просто проигнорируйте письмо.

                WSPA
                """.formatted(
                userName != null && !userName.isBlank() ? userName : "пользователь",
                code
        );
    }
}