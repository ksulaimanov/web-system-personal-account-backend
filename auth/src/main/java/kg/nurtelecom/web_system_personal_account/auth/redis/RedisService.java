package kg.nurtelecom.web_system_personal_account.auth.redis;

import kg.nurtelecom.web_system_personal_account.common.exception.RedisUnavailableException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void set(String key, Object value, long ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl, TimeUnit.SECONDS);
        } catch (RedisConnectionFailureException | RedisSystemException rex) {
            throw new RedisUnavailableException("Redis unavailable", rex);
        }
    }

    public Optional<Object> get(String key) {
        try {
            return Optional.ofNullable(redisTemplate.opsForValue().get(key));
        } catch (RedisConnectionFailureException | RedisSystemException rex) {
            throw new RedisUnavailableException("Redis unavailable", rex);
        }
    }

    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (RedisConnectionFailureException | RedisSystemException rex) {
            throw new RedisUnavailableException("Redis unavailable", rex);
        }
    }
}
