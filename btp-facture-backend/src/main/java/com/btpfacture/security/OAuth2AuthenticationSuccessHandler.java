package com.btpfacture.security;

import com.btpfacture.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Handler appelé après un login OAuth2 Google réussi.
 * Génère les cookies JWT et redirige vers le frontend React.
 */
@Slf4j
@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

        private final AuthService authService;

        public OAuth2AuthenticationSuccessHandler(@Lazy AuthService authService) {
                this.authService = authService;
        }

        @Value("${app.oauth2.success-redirect-url}")
        private String successRedirectUrl;

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request,
                        HttpServletResponse response,
                        Authentication authentication) throws IOException {

                OAuth2UserPrincipal principal = (OAuth2UserPrincipal) authentication.getPrincipal();
                var user = principal.getUser();

                log.info("OAuth2 Google login réussi pour : {}", user.getEmail());

                boolean setupRequired = user.getTenant() == null;

                // Génère les cookies JWT uniquement si le tenant est configuré
                if (!setupRequired) {
                        var customUserDetails = CustomUserDetails.from(user);
                        authService.issueTokenCookies(customUserDetails, response);
                }

                // Redirige vers le frontend avec l'indicateur de setup si nécessaire
                String targetUrl = UriComponentsBuilder.fromUriString(successRedirectUrl)
                                .queryParamIfPresent("setupRequired",
                                                setupRequired ? java.util.Optional.of("true")
                                                                : java.util.Optional.empty())
                                .queryParamIfPresent("userId",
                                                setupRequired ? java.util.Optional.of(user.getId().toString())
                                                                : java.util.Optional.empty())
                                .build()
                                .toUriString();

                getRedirectStrategy().sendRedirect(request, response, targetUrl);
        }
}
