package com.apexiom.core.security.config;

import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private static UserRepository staticUserRepository;

    @Autowired
    public SecurityUtils(UserRepository userRepository) {
        staticUserRepository = userRepository;
    }

    public Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal().equals("anonymousUser")) return null;

        Object principal = auth.getPrincipal();

        String email = null;

        if (principal instanceof User) {
            return ((User) principal).getId();
        } else if (principal instanceof org.springframework.security.core.userdetails.User) {
            email = ((org.springframework.security.core.userdetails.User) principal).getUsername();
        }

        if (email != null) {
            return staticUserRepository.findByEmail(email).map(User::getId).orElse(null);
        }

        return null;
    }
}
