package com.btpfacture.security;

import com.btpfacture.config.JwtConfig;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.User;
import com.btpfacture.entity.enums.UserRole;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtTokenProviderTest {

    @Mock
    private JwtConfig jwtConfig;

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() throws Exception {
        // Génération d'une paire de clés RSA pour les tests
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair keyPair = generator.generateKeyPair();

        when(jwtConfig.getPrivateKey()).thenReturn(keyPair.getPrivate());
        when(jwtConfig.getPublicKey()).thenReturn(keyPair.getPublic());
        when(jwtConfig.getAccessTokenExpiration()).thenReturn(900L);
        when(jwtConfig.getIssuer()).thenReturn("btp-facture-test");

        Tenant tenant = new Tenant();
        tenant.setId(1L);
        tenant.setNom("Test Entreprise");

        User user = new User();
        user.setId(10L);
        user.setEmail("test@example.com");
        user.setPrenom("Jean");
        user.setNom("Dupont");
        user.setRole(UserRole.ROLE_ADMIN);
        user.setTenant(tenant);
        user.setActif(true);

        userDetails = CustomUserDetails.from(user);
    }

    @Test
    void generateAccessToken_shouldReturnNonNullToken() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void validateAndExtractClaims_shouldExtractUserIdAndTenantId() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        Claims claims = jwtTokenProvider.validateAndExtractClaims(token);

        assertThat(jwtTokenProvider.extractUserId(claims)).isEqualTo(10L);
        assertThat(jwtTokenProvider.extractTenantId(claims)).isEqualTo(1L);
    }

    @Test
    void isTokenExpired_shouldReturnFalseForFreshToken() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        assertThat(jwtTokenProvider.isTokenExpired(token)).isFalse();
    }

    @Test
    void validateAndExtractClaims_withTamperedToken_shouldThrow() {
        String token = jwtTokenProvider.generateAccessToken(userDetails);
        String tampered = token.substring(0, token.length() - 10) + "tampered12";

        assertThatThrownBy(() -> jwtTokenProvider.validateAndExtractClaims(tampered))
                .isInstanceOf(Exception.class);
    }
}
