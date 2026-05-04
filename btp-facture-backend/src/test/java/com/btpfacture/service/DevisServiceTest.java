package com.btpfacture.service;

import com.btpfacture.dto.request.DevisLigneRequest;
import com.btpfacture.dto.request.DevisRequest;
import com.btpfacture.dto.response.DevisResponse;
import com.btpfacture.entity.*;
import com.btpfacture.entity.enums.DevisStatut;
import com.btpfacture.exception.BusinessException;
import com.btpfacture.exception.ResourceNotFoundException;
import com.btpfacture.mapper.DevisMapper;
import com.btpfacture.repository.ChantierRepository;
import com.btpfacture.repository.DevisRepository;
import com.btpfacture.repository.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DevisServiceTest {

    @Mock
    DevisRepository devisRepository;
    @Mock
    ChantierRepository chantierRepository;
    @Mock
    TenantRepository tenantRepository;
    @Mock
    DevisMapper devisMapper;
    @Mock
    NumeroService numeroService;

    @InjectMocks
    DevisService devisService;

    private Tenant tenant;
    private Chantier chantier;
    private Devis devis;

    @BeforeEach
    void setUp() {
        tenant = new Tenant();
        tenant.setId(1L);

        chantier = new Chantier();
        chantier.setId(50L);
        chantier.setTenant(tenant);

        devis = new Devis();
        devis.setId(200L);
        devis.setTenant(tenant);
        devis.setChantier(chantier);
        devis.setStatut(DevisStatut.BROUILLON);
        devis.setLignes(new ArrayList<>());
    }

    @Test
    void findById_shouldReturnDevis_whenBelongsToTenant() {
        DevisResponse expected = DevisResponse.builder().build();
        when(devisRepository.findById(200L)).thenReturn(Optional.of(devis));
        when(devisMapper.toResponse(devis)).thenReturn(expected);

        assertThat(devisService.findById(200L, 1L)).isEqualTo(expected);
    }

    @Test
    void findById_shouldThrow_whenDifferentTenant() {
        Tenant other = new Tenant();
        other.setId(99L);
        devis.setTenant(other);
        when(devisRepository.findById(200L)).thenReturn(Optional.of(devis));

        assertThatThrownBy(() -> devisService.findById(200L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_shouldAssignNumeroAndStatutBrouillon() {
        DevisRequest request = new DevisRequest();
        request.setChantierId(50L);
        request.setLignes(List.of());

        when(tenantRepository.getReferenceById(1L)).thenReturn(tenant);
        when(chantierRepository.findById(50L)).thenReturn(Optional.of(chantier));
        when(devisMapper.toEntity(request)).thenReturn(devis);
        when(numeroService.prochainNumeroDevis(tenant)).thenReturn("DEV-2026-0001");
        when(devisRepository.save(any())).thenReturn(devis);
        when(devisMapper.toResponse(devis)).thenReturn(DevisResponse.builder().build());

        devisService.create(request, 1L);

        assertThat(devis.getNumero()).isEqualTo("DEV-2026-0001");
        assertThat(devis.getStatut()).isEqualTo(DevisStatut.BROUILLON);
    }

    @Test
    void delete_shouldThrow_whenDevisNotBrouillon() {
        devis.setStatut(DevisStatut.ACCEPTE);
        when(devisRepository.findById(200L)).thenReturn(Optional.of(devis));

        assertThatThrownBy(() -> devisService.delete(200L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("brouillon");
    }

    @Test
    void calculerMontants_shouldComputeTotals() {
        // Vérification indirecte : création d'un devis avec une ligne
        DevisLigne ligne = new DevisLigne();
        ligne.setPrixUnitaireHt(new BigDecimal("100.00"));
        ligne.setQuantite(new BigDecimal("2"));
        ligne.setTauxTva(new BigDecimal("20"));

        DevisRequest request = new DevisRequest();
        request.setChantierId(50L);

        DevisLigneRequest ligneReq = new DevisLigneRequest();
        ligneReq.setPrixUnitaireHt(new BigDecimal("100.00"));
        ligneReq.setQuantite(new BigDecimal("2"));
        ligneReq.setTauxTva(new BigDecimal("20"));
        request.setLignes(List.of(ligneReq));

        when(tenantRepository.getReferenceById(1L)).thenReturn(tenant);
        when(chantierRepository.findById(50L)).thenReturn(Optional.of(chantier));
        when(devisMapper.toEntity(request)).thenReturn(devis);
        when(devisMapper.toLigneEntity(ligneReq)).thenReturn(ligne);
        when(numeroService.prochainNumeroDevis(tenant)).thenReturn("DEV-2026-0001");
        when(devisRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(devisMapper.toResponse(any())).thenReturn(DevisResponse.builder().build());

        devisService.create(request, 1L);

        // montantHt = 100 * 2 = 200, montantTva = 200 * 20% = 40, totalTtc = 240
        assertThat(devis.getTotalHt()).isEqualByComparingTo("200.00");
        assertThat(devis.getTotalTva()).isEqualByComparingTo("40.00");
        assertThat(devis.getTotalTtc()).isEqualByComparingTo("240.00");
    }
}
