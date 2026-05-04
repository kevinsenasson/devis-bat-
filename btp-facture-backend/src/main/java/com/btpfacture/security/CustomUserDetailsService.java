package com.btpfacture.security;

import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service de chargement des utilisateurs pour Spring Security.
 * Utilisé lors de l'authentification par email/mot de passe.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé avec l'email : " + email));

        if (!user.isActif()) {
            throw new UsernameNotFoundException("Compte désactivé : " + email);
        }

        return CustomUserDetails.from(user);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", userId));

        return CustomUserDetails.from(user);
    }
}
