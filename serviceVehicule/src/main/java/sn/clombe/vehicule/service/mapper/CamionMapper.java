package sn.clombe.vehicule.service.mapper;

import org.mapstruct.*;
import sn.clombe.vehicule.domain.Camion;
import sn.clombe.vehicule.domain.Vehicule;
import sn.clombe.vehicule.service.dto.CamionDTO;
import sn.clombe.vehicule.service.dto.VehiculeDTO;

/**
 * Mapper for the entity {@link Camion} and its DTO {@link CamionDTO}.
 */
@Mapper(componentModel = "spring")
public interface CamionMapper extends EntityMapper<CamionDTO, Camion> {
    @Mapping(target = "vehicule", source = "vehicule", qualifiedByName = "vehiculeId")
    CamionDTO toDto(Camion s);

    @Named("vehiculeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    VehiculeDTO toDtoVehiculeId(Vehicule vehicule);
}
