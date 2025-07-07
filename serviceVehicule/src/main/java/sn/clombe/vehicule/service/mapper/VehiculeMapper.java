package sn.clombe.vehicule.service.mapper;

import org.mapstruct.*;
import sn.clombe.vehicule.domain.Coordonnees;
import sn.clombe.vehicule.domain.Vehicule;
import sn.clombe.vehicule.service.dto.CoordonneesDTO;
import sn.clombe.vehicule.service.dto.VehiculeDTO;

/**
 * Mapper for the entity {@link Vehicule} and its DTO {@link VehiculeDTO}.
 */
@Mapper(componentModel = "spring")
public interface VehiculeMapper extends EntityMapper<VehiculeDTO, Vehicule> {
    @Mapping(target = "coordonneeActuelle", source = "coordonneeActuelle", qualifiedByName = "coordonneesId")
    VehiculeDTO toDto(Vehicule s);

    @Named("coordonneesId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CoordonneesDTO toDtoCoordonneesId(Coordonnees coordonnees);
}
