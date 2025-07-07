package sn.clombe.reservation.service.mapper;

import org.mapstruct.*;
import sn.clombe.reservation.domain.Coordonnees;
import sn.clombe.reservation.service.dto.CoordonneesDTO;

/**
 * Mapper for the entity {@link Coordonnees} and its DTO {@link CoordonneesDTO}.
 */
@Mapper(componentModel = "spring")
public interface CoordonneesMapper extends EntityMapper<CoordonneesDTO, Coordonnees> {}
