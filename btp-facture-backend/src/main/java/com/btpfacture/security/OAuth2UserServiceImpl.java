package com.btpfacture.security;

import com.btpfacture.entity.User;
import com.btpfacture.entity.enums.AuthProvider;
import com.btpfacture.entity.enums.UserRole;
import com.btpfacture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service OAuth2 séparé pour le traitement des utilisateurs Google.
 * Appelé par Spring Security après le callback OAuth2 Google.
 * <p>
 * Comportement :
 * - Utilisateur existant (par email) → mise à jour des infos Google
 * - Nouvel utilisateur → création sans tenant (setupRequired = true)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2UserServiceImpl extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    /**
     * Clé stockée dans la session pour indiquer si l'utilisateur doit créer son
     * tenant.
     */
    public static final String SETUP_REQUIRED_ATTR = "setupRequired";

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        if (!"google".equalsIgnoreCase(registrationId)) {
            throw new OAuth2AuthenticationException("Provider non supporté : " + registrationId);
        }

        return processGoogleUser(oAuth2User);
    }

    private OAuth2User processGoogleUser(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        String googleId = oAuth2User.getAttribute("sub");
        String prenom = oAuth2User.getAttribute("given_name");
        String nom = oAuth2User.getAttribute("family_name");

        if (email == null || googleId == null) {
            throw new OAuth2AuthenticationException(
                    "Impossible de récupérer l'email ou l'ID Google. " +
                            "Vérifiez les scopes OAuth2 configurés.");
        }

        // Recherche par email d'abord (un utilisateur peut avoir créé un compte local)
        User user = userRepository.findByEmail(email)
                .map(existingUser -> updateExistingUser(existingUser, googleId, prenom, nom))
                .orElseGet(() -> createNewOAuth2User(email, googleId, prenom, nom));

        log.info("Authentification OAuth2 Google pour : {} (userId={})", email, user.getId());

        return new OAuth2UserPrincipal(user, oAuth2User.getAttributes());
    }

    private User updateExistingUser(User user, String googleId, String prenom, String nom) {
        // Met à jour le provider ID si l'utilisateur se connecte maintenant via Google
        if (user.getProviderId() == null) {
            user.setProviderId(googleId);
            user.setAuthProvider(AuthProvider.GOOGLE);
        }
        // Mise à jour optionnelle du nom si vide
        if (user.getPrenom() == null && prenom != null) {
            user.setPrenom(prenom);
        }
        if (user.getNom() == null && nom != null) {
            user.setNom(nom);
        }
        return userRepository.save(user);
    }

    private User createNewOAuth2User(String email, String googleId, String prenom, String nom) {
        // Nouvel utilisateur sans tenant → il devra configurer son entreprise
        User newUser = User.builder()
                .email(email)
                .prenom(prenom != null ? prenom : "")
                .nom(nom != null ? nom : "")
                .authProvider(AuthProvider.GOOGLE)
                .providerId(googleId)
                .role(UserRole.ROLE_ADMIN) // Premier utilisateur = admin de son entreprise
                .actif(true)
                // Pas de tenant pour l'instant, sera créé lors du setup
                .build();

        return userRepository.save(newUser);
    }
}
