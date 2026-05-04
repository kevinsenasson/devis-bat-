package com.btpfacture.service;

import com.btpfacture.dto.request.ChantierRequest;
import com.btpfacture.dto.response.ChantierResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.Chantier;
import com.btpfacture.entity.Client;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.enums.ChantierStatut;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.ChantierMapper;
import com.btpfacture.repository.ChantierRepository;
import com.btpfacture.repository.ClientRepository;
import com.btpfacture.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChantierService {

    private final ChantierRepository chantierRepository;
    private final ClientRepository clientRepository;
    private final TenantRepository tenantRepository;
    private final ChantierMapper chantierMapper;

    public PageResponse<ChantierResponse> findAll(Long tenantId, ChantierStatut statut, Pageable pageable) {
        var page = (statut != null)
                ? chantierRepository.findAllByTenantIdAndStatut(tenantId, statut, pageable)
                : chantierRepository.findAllByTenantId(tenantId, pageable);
        return PageResponse.of(page.map(chantierMapper::toResponse));
    }

    public ChantierResponse findById(Long chantierId, Long tenantId) {
        return chantierMapper.toResponse(getChantierOfTenant(chantierId, tenantId));
    }

    @Transactional
    public ChantierResponse create(ChantierRequest request, Long tenantId) {
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", request.getClientId()));
        if (!client.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Client", "id", request.getClientId());
        }

        Chantier chantier = chantierMapper.toEntity(request);
        chantier.setTenant(tenant);
        chantier.setClient(client);
        chantier.setStatut(ChantierStatut.EN_COURS);
        return chantierMapper.toResponse(chantierRepository.save(chantier));
    }

    @Transactional
    public ChantierResponse update(Long chantierId, ChantierRequest request, Long tenantId) {
        Chantier chantier = getChantierOfTenant(chantierId, tenantId);
        chantierMapper.updateEntity(request, chantier);
        return chantierMapper.toResponse(chantierRepository.save(chantier));
    }

    @Transactional
    public void changerStatut(Long chantierId, ChantierStatut statut, Long tenantId) {
        Chantier chantier = getChantierOfTenant(chantierId, tenantId);
        chantier.setStatut(statut);
        chantierRepository.save(chantier);
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private Chantier getChantierOfTenant(Long chantierId, Long tenantId) {
        Chantier chantier = chantierRepository.findById(chantierId)
                .orElseThrow(() -> new ResourceNotFoundException("Chantier", "id", chantierId));
        if (!chantier.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Chantier", "id", chantierId);
        }
        return chantier;
    }
}
