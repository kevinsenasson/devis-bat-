package com.btpfacture.service;

import com.btpfacture.dto.response.UserResponse;
import com.btpfacture.entity.User;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.UserMapper;
import com.btpfacture.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserResponse> findAllByTenant(Long tenantId) {
        return userRepository.findAllByTenantIdAndActifTrue(tenantId)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse findById(Long userId, Long tenantId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (!user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        return userMapper.toResponse(user);
    }

    @Transactional
    public void desactiverUtilisateur(Long userId, Long tenantId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (!user.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        user.setActif(false);
        userRepository.save(user);
    }
}
