package co.karyasetu.security;

import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.model.UserAccount;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public UserAccount getCurrentUser() {
        return getAuthenticatedUser();
    }

    public static UserAccount getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserAccount user)) {
            throw new UnauthorizedException("Login zaroori hai");
        }
        return user;
    }
}
