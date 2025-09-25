package co.nz.mcrd.validation;

import co.nz.mcrd.exception.AccountLimitExceededException;
import co.nz.mcrd.exception.OffensiveNicknameException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Set;

/**
 * Utility class for validating account nicknames and enforcing customer account limits.
 * Chosen for simplicity, though this could be enhanced or integrated with
 * the Jakarta Validation framework if needed.
 */
@Component
public class AccountValidator {
    private final Set<String> OFFENSIVE_NICKNAMES = Set.of("badWord", "anotherBadWord", "offensiveWord");
    private static final Logger log = LoggerFactory.getLogger(AccountValidator.class);


    public void validateNickName(String nickName) {
        if (nickName != null && (nickName.length() < 5 || nickName.length() > 30)) {
            log.debug("Validation failed: nickname '{}' length not within 5–30 characters", nickName);
            throw new IllegalArgumentException("Nickname must be between 5 and 30 characters");
        }
        if (nickName != null && OFFENSIVE_NICKNAMES.contains(nickName.toLowerCase())) {
            log.debug("Validation failed: nickname '{}' is offensive", nickName);
            throw new OffensiveNicknameException("Nickname is offensive, please choose another");
        }
    }

    public void validateAccountLimit(long currentCount) {
        if (currentCount >= 5) {
            log.warn("Validation failed: customer already has {} accounts", currentCount);
            throw new AccountLimitExceededException("Single customer cannot create more than 5 accounts");
        }
    }
}
