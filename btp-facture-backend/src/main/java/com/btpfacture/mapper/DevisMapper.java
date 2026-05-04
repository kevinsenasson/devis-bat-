package com.btpfacture.mapper;

import com.btpfacture.dto.request.DevisLigneRequest;
import com.btpfacture.dto.request.DevisRequest;
import com.btpfacture.dto.response.DevisLigneResponse;
import com.btpfacture.dto.response.DevisResponse;
import com.btpfacture.entity.Devis;
import com.btpfacture.entity.DevisLigne;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DevisMapper {

    @Mapping(source = "chantier.id", target = "chantierId")
    @Mapping(source = "chantier.libelle", target = "chantierLibelle")
    @Mapping(source = "chantier.client.nomComplet", target = "clientNomComplet")
    DevisResponse toResponse(Devis devis);

    DevisLigneResponse toLigneResponse(DevisLigne ligne);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "chantier", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "lignes", ignore = true)
    @Mapping(target = "yousignSignatureRequestId", ignore = true)
    @Mapping(target = "dateSignature", ignore = true)
    @Mapping(target = "pdfUrl", ignore = true)
    @Mapping(target = "totalHt", ignore = true)
    @Mapping(target = "totalTtc", ignore = true)
    @Mapping(target = "totalTva", ignore = true)
    Devis toEntity(DevisRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "devis", ignore = true)
    @Mapping(target = "montantHt", ignore = true)
    @Mapping(target = "montantTva", ignore = true)
    @Mapping(target = "montantTtc", ignore = true)
    DevisLigne toLigneEntity(DevisLigneRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "chantier", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "lignes", ignore = true)
    @Mapping(target = "yousignSignatureRequestId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "totalHt", ignore = true)
    @Mapping(target = "totalTva", ignore = true)
    @Mapping(target = "totalTtc", ignore = true)
    @Mapping(target = "pdfUrl", ignore = true)
    @Mapping(target = "dateSignature", ignore = true)
    void updateEntity(DevisRequest request, @MappingTarget Devis devis);
}
