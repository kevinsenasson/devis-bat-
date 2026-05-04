package com.btpfacture.mapper;

import com.btpfacture.dto.request.ChantierRequest;
import com.btpfacture.dto.response.ChantierResponse;
import com.btpfacture.entity.Chantier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ChantierMapper {

    @Mapping(source = "client.id", target = "clientId")
    @Mapping(source = "client.nomComplet", target = "clientNomComplet")
    ChantierResponse toResponse(Chantier chantier);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "dateFinReelle", ignore = true)
    Chantier toEntity(ChantierRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenant", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "dateFinReelle", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ChantierRequest request, @MappingTarget Chantier chantier);
}
