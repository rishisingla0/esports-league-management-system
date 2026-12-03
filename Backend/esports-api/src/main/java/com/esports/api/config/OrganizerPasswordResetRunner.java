
package com.esports.api.config;

import com.esports.api.entity.User;
import com.esports.api.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@ConditionalOnProperty(
    name = "app.reset-organizer.enabled",
    havingValue = "true"
)
public class OrganizerPasswordResetRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.reset-organizer.email}")
    private String email;

    @Value("${app.reset-organizer.password}")
    private String newPassword;

    public OrganizerPasswordResetRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (newPassword == null ||
                newPassword.length() < 8 ||
                newPassword.length() > 72) {
            throw new IllegalStateException(
                "Password must contain 8–72 characters"
            );
        }

        User user = userRepository.findByEmail(
            email.trim().toLowerCase(Locale.ROOT)
        ).orElseThrow(() ->
            new IllegalStateException("Organizer account not found")
        );

        if (!"ORGANIZER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException(
                "The selected account is not an Organizer"
            );
        }

        user.setPasswordHash(
            passwordEncoder.encode(newPassword)
        );

        userRepository.save(user);

        System.out.println(
            "Organizer password successfully reset for: " + user.getEmail()
        );
    }
}
