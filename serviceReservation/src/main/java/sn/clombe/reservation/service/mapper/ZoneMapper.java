package sn.clombe.reservation.service.mapper;

import org.mapstruct.*;
import sn.clombe.reservation.domain.Coordonnees;
import sn.clombe.reservation.domain.Zone;
import sn.clombe.reservation.service.dto.CoordonneesDTO;
import sn.clombe.reservation.service.dto.ZoneDTO;

/**
 * Mapper for the entity {@link Zone} and its DTO {@link ZoneDTO}.
 */
@Mapper(componentModel = "spring")
public interface ZoneMapper extends EntityMapper<ZoneDTO, Zone> {
    @Mapping(target = "coordonnees", source = "coordonnees", qualifiedByName = "coordonneesId")
    ZoneDTO toDto(Zone s);

    @Named("coordonneesId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CoordonneesDTO toDtoCoordonneesId(Coordonnees coordonnees);
}
