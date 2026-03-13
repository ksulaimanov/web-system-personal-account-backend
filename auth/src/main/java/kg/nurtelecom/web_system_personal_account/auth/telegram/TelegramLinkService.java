package kg.nurtelecom.web_system_personal_account.auth.telegram;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserTelegramEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserTelegramRepository;
import kg.nurtelecom.web_system_personal_account.auth.service.NormalizePhoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TelegramLinkService {

    private final AuthUserRepository userRepository;
    private final AuthUserTelegramRepository telegramRepository;
    private final NormalizePhoneService normalizePhoneService;

    public Optional<AuthUserEntity> findUserByPhone(String phone) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);
        return userRepository.findByPhone(normalizedPhone);
    }

    public Optional<AuthUserTelegramEntity> findUserById(UUID userId) {
        return telegramRepository.findByUserId(userId);
    }

    public AuthUserTelegramEntity getActiveByUserId(UUID id) {
        return telegramRepository.findByUserId(id)
                .filter(AuthUserTelegramEntity::isActive)
                .orElse(null);
    }

    public void linkTelegramToUser(String phone, long chatId) {
        String normalizedPhone = normalizePhoneService.normalizePhone(phone);

        AuthUserEntity user = userRepository.findByPhone(normalizedPhone).orElseThrow();

        Optional<AuthUserTelegramEntity> existingUser = telegramRepository.findByUserId(user.getId());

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

        telegramRepository.save(telegramEntity);
    }
}
