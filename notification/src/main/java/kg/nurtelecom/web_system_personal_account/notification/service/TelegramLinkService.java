package kg.nurtelecom.web_system_personal_account.notification.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class TelegramLinkService {
    private final AuthUserRepository authUserRepository;
    private final AuthUserTelegramRepository authUserTelegramRepository;

    public TelegramLinkService(AuthUserRepository authUserRepository, AuthUserTelegramRepository authUserTelegramRepository) {
        this.authUserRepository = authUserRepository;
        this.authUserTelegramRepository = authUserTelegramRepository;
    }

    @Transactional
    public void linkTelegramToUser(String phone, long chatId) {
        AuthUserEntity user = authUserRepository.findByPhone(phone).orElseThrow();

        Optional<AuthUserTelegramEntity> existingUser = authUserTelegramRepository.findByUserId(user.getId());

        AuthUserTelegramEntity telegramEntity;

        if (existingUser.isPresent()) {
            telegramEntity = existingUser.get();
            telegramEntity.setChatId(chatId);
            telegramEntity.setActive(true);
        } else {
            telegramEntity = new AuthUserTelegramEntity();
            telegramEntity.setUser(user);
            telegramEntity.setChatId(chatId);
            telegramEntity.setActive(true);
            telegramEntity.setLinkedAt(OffsetDateTime.now());
        }

        authUserTelegramRepository.save(telegramEntity);
    }
}
