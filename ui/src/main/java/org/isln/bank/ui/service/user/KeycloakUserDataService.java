package org.isln.bank.ui.service.user;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@Profile("prod")
public class KeycloakUserDataService implements UserDataService {
    private static final String LOGIN_CLAIM = "preferred_username";

    @Override
    public String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof OAuth2AuthenticationToken token)
                || !(token.getPrincipal() instanceof OidcUser user)) {
            return null;
        }

        String login = user.getIdToken().getClaimAsString(LOGIN_CLAIM);
        return login != null ? login : user.getName();
    }
}
