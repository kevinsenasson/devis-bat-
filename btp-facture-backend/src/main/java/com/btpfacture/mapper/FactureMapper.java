package com.btpfacture.mapper;

import com.btpfacture.dto.request.FactureLigneRequest;
import com.btpfacture.dto.request.FactureRequest;
import com.btpfacture.dto.response.FactureLigneResponse;
import com.btpfacture.dto.response.FactureResponse;
import com.btpfacture.entity.Facture;
import com.btpfacture.entity.FactureLigne;
import com.btpfacture.dto.response.PaiementResponse;
import com.btpfacture.entity.Paiement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FactureMapper {

    @Mapping(source = "chantier.id", target = "chantierId")
    @Mapping(source = "chantier.libelle", target = "chantierLibelle")
    @Mapping(source = "chantier.client.nomComplet", target = "clientNomComplet")
    @Mapping(source = "devis.id", target = "devisId")
    @Mapping(source = "devis.numero", target = "devisNumero")
    FactureResponse toResponse(Facture facture);

    @Mapping(source = "facture.id", target = "factureId")
    @Mapping(source = "facture.numero", target = "factureNumero")
    PaiementResponse toPaiementResponse(Paiement paiement);

    FactureLigneResponse toLigneResponse(FactureLigne ligne);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "chantier", ignore = true)
    @Mapping(target = "devis", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "lignes", ignore = true)
    @Mapping(target = "paiements", ignore = true)
    Facture toEntity(FactureRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "facture", ignore = true)
    @Mapping(target = "montantHt", ignore = true)
    @Mapping(target = "montantTva", ignore = true)
    @Mapping(target = "montantTtc", ignore = true)
    FactureLigne toLigneEntity(FactureLigneRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "chantier", ignore = true)
    @Mapping(target = "devis", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "lignes", ignore = true)
    @Mapping(target = "paiements", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(FactureRequest request, @MappingTarget Facture facture);
}
