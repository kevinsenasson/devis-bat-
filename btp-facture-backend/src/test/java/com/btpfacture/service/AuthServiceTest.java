package com.btpfacture.service;

import com.btpfacture.config.JwtConfig;
import com.btpfacture.dto.request.LoginRequest;
import com.btpfacture.dto.request.RegisterRequest;
import com.btpfacture.dto.response.AuthResponse;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.User;
import com.btpfacture.entity.enums.UserRole;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.repository.RefreshTokenRepository;
import com.btpfacture.repository.TenantRepository;
import com.btpfacture.repository.UserRepository;
import com.btpfacture.security.CustomUserDetails;
import com.btpfacture.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    UserRepository userRepository;
    @Mock
    TenantRepository tenantRepository;
    @Mock
    RefreshTokenRepository refreshTokenRepository;
    @Mock
    JwtTokenProvider jwtTokenProvider;
    @Mock
    JwtConfig jwtConfig;
    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AuthService authService;

    private User user;
    private Tenant tenant;
    private HttpServletResponse httpResponse;

    @BeforeEach
    void setUp() {
        tenant = new Tenant();
        tenant.setId(1L);
        tenant.setNom("Bâti Pro");

        user = new User();
        user.setId(10L);
        user.setEmail("admin@batipro.fr");
        user.setRole(UserRole.ROLE_ADMIN);
        user.setActif(true);
        user.setTenant(tenant);

        httpResponse = mock(HttpServletResponse.class);
    }

    @Test
    void register_shouldThrowIfEmailAlreadyExists() {
        when(userRepository.existsByEmail("admin@batipro.fr")).thenReturn(true);

        RegisterRequest request = new RegisterRequest();
        request.setEmail("admin@batipro.fr");

        assertThatThrownBy(() -> authService.register(request, httpResponse))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Un compte existe déjà");
    }

    @Test
    void register_shouldCreateTenantAndUser() {
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(tenantRepository.save(any())).thenReturn(tenant);
        when(userRepository.save(any())).thenReturn(user);
        when(userRepository.getReferenceById(any())).thenReturn(user);
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access.token.value");
        when(jwtConfig.getAccessTokenExpiration()).thenReturn(900L);
        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(604800L);
        when(passwordEncoder.encode(any())).thenReturn("hashed");

        RegisterRequest request = new RegisterRequest();
        request.setEmail("admin@batipro.fr");
        request.setPassword("Password1!");
        request.setPrenom("Jean");
        request.setNom("Dupont");
        request.setNomEntreprise("Bâti Pro");

        AuthResponse result = authService.register(request, httpResponse);

        assertThat(result).isNotNull();
        verify(tenantRepository, times(1)).save(any(Tenant.class));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void login_shouldReturnAuthResponse() {
        CustomUserDetails principal = CustomUserDetails.from(user);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(userRepository.getReferenceById(any())).thenReturn(user);
        when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access.token.value");
        when(jwtConfig.getAccessTokenExpiration()).thenReturn(900L);
        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(604800L);

        LoginRequest request = new LoginRequest();
        request.setEmail("admin@batipro.fr");
        request.setPassword("Password1!");

        AuthResponse result = authService.login(request, httpResponse);

        assertThat(result.getEmail()).isEqualTo("admin@batipro.fr");
        assertThat(result.getTenantId()).isEqualTo(1L);
    }
}
