package com.btpfacture.service;

import com.btpfacture.dto.request.ClientRequest;
import com.btpfacture.dto.response.ClientResponse;
import com.btpfacture.entity.Client;
import com.btpfacture.entity.Tenant;
import com.btpfacture.entity.enums.TypeClient;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.ClientMapper;
import com.btpfacture.repository.ClientRepository;
import com.btpfacture.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    ClientRepository clientRepository;
    @Mock
    TenantRepository tenantRepository;
    @Mock
    ClientMapper clientMapper;

    @InjectMocks
    ClientService clientService;

    private Tenant tenant;
    private Client client;

    @BeforeEach
    void setUp() {
        tenant = new Tenant();
        tenant.setId(1L);

        client = new Client();
        client.setId(100L);
        client.setTenant(tenant);
        client.setTypeClient(TypeClient.PROFESSIONNEL);
        client.setRaisonSociale("Maçonnerie Dupont");
        client.setActif(true);
    }

    @Test
    void findById_shouldReturnClient_whenBelongsToTenant() {
        ClientResponse expectedResponse = ClientResponse.builder().build();
        when(clientRepository.findById(100L)).thenReturn(Optional.of(client));
        when(clientMapper.toResponse(client)).thenReturn(expectedResponse);

        ClientResponse result = clientService.findById(100L, 1L);

        assertThat(result).isEqualTo(expectedResponse);
    }

    @Test
    void findById_shouldThrowNotFound_whenClientBelongsToDifferentTenant() {
        Tenant other = new Tenant();
        other.setId(99L);
        client.setTenant(other);

        when(clientRepository.findById(100L)).thenReturn(Optional.of(client));

        assertThatThrownBy(() -> clientService.findById(100L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_shouldSaveAndReturnResponse() {
        ClientRequest request = new ClientRequest();
        ClientResponse expectedResponse = ClientResponse.builder().build();

        when(tenantRepository.getReferenceById(1L)).thenReturn(tenant);
        when(clientMapper.toEntity(request)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(client);
        when(clientMapper.toResponse(client)).thenReturn(expectedResponse);

        ClientResponse result = clientService.create(request, 1L);

        assertThat(result).isEqualTo(expectedResponse);
        verify(clientRepository).save(client);
    }

    @Test
    void delete_shouldSetActifFalse() {
        when(clientRepository.findById(100L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any())).thenReturn(client);

        clientService.delete(100L, 1L);

        assertThat(client.isActif()).isFalse();
        verify(clientRepository).save(client);
    }
}
