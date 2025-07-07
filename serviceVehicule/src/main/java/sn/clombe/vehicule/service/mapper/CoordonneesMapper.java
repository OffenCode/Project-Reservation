package sn.clombe.vehicule.service.mapper;

import org.mapstruct.*;
import sn.clombe.vehicule.domain.Coordonnees;
import sn.clombe.vehicule.service.dto.CoordonneesDTO;

/**
 * Mapper for the entity {@link Coordonnees} and its DTO {@link CoordonneesDTO}.
 */
@Mapper(componentModel = "spring")
public interface CoordonneesMapper extends EntityMapper<CoordonneesDTO, Coordonnees> {}
