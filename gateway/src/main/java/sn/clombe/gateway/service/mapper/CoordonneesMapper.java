package sn.clombe.gateway.service.mapper;

import org.mapstruct.*;
import sn.clombe.gateway.domain.Coordonnees;
import sn.clombe.gateway.service.dto.CoordonneesDTO;

/**
 * Mapper for the entity {@link Coordonnees} and its DTO {@link CoordonneesDTO}.
 */
@Mapper(componentModel = "spring")
public interface CoordonneesMapper extends EntityMapper<CoordonneesDTO, Coordonnees> {}
