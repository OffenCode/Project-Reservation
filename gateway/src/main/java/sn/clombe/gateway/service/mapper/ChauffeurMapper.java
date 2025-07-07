package sn.clombe.gateway.service.mapper;

import org.mapstruct.*;
import sn.clombe.gateway.domain.Chauffeur;
import sn.clombe.gateway.domain.Proprietaire;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.service.dto.ChauffeurDTO;
import sn.clombe.gateway.service.dto.ProprietaireDTO;
import sn.clombe.gateway.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Chauffeur} and its DTO {@link ChauffeurDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChauffeurMapper extends EntityMapper<ChauffeurDTO, Chauffeur> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "proprietaire", source = "proprietaire", qualifiedByName = "proprietaireId")
    ChauffeurDTO toDto(Chauffeur s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("proprietaireId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProprietaireDTO toDtoProprietaireId(Proprietaire proprietaire);
}
