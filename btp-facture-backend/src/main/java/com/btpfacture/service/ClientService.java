package com.btpfacture.service;

import com.btpfacture.dto.request.ClientRequest;
import com.btpfacture.dto.response.ClientResponse;
import com.btpfacture.dto.response.PageResponse;
import com.btpfacture.entity.Client;
import com.btpfacture.entity.Tenant;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.ClientMapper;
import com.btpfacture.repository.ClientRepository;
import com.btpfacture.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final TenantRepository tenantRepository;
    private final ClientMapper clientMapper;

    public PageResponse<ClientResponse> findAll(Long tenantId, String search, Pageable pageable) {
        Page<Client> page = (search != null && !search.isBlank())
                ? clientRepository.searchByTenantId(tenantId, search, pageable)
                : clientRepository.findAllByTenantIdAndActifTrue(tenantId, pageable);
        return PageResponse.of(page.map(clientMapper::toResponse));
    }

    public ClientResponse findById(Long clientId, Long tenantId) {
        return clientMapper.toResponse(getClientOfTenant(clientId, tenantId));
    }

    @Transactional
    public ClientResponse create(ClientRequest request, Long tenantId) {
        Tenant tenant = tenantRepository.getReferenceById(tenantId);
        Client client = clientMapper.toEntity(request);
        client.setTenant(tenant);
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(Long clientId, ClientRequest request, Long tenantId) {
        Client client = getClientOfTenant(clientId, tenantId);
        clientMapper.updateEntity(request, client);
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Transactional
    public void delete(Long clientId, Long tenantId) {
        Client client = getClientOfTenant(clientId, tenantId);
        client.setActif(false);
        clientRepository.save(client);
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private Client getClientOfTenant(Long clientId, Long tenantId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));
        if (!client.getTenant().getId().equals(tenantId)) {
            throw new ResourceNotFoundException("Client", "id", clientId);
        }
        return client;
    }
}
