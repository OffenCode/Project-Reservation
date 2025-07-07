package sn.clombe.gateway.service.mapper;

import org.mapstruct.*;
import sn.clombe.gateway.domain.Admin;
import sn.clombe.gateway.domain.Client;
import sn.clombe.gateway.domain.Coordonnees;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.service.dto.AdminDTO;
import sn.clombe.gateway.service.dto.ClientDTO;
import sn.clombe.gateway.service.dto.CoordonneesDTO;
import sn.clombe.gateway.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Client} and its DTO {@link ClientDTO}.
 */
@Mapper(componentModel = "spring")
public interface ClientMapper extends EntityMapper<ClientDTO, Client> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "coordonneeActuelle", source = "coordonneeActuelle", qualifiedByName = "coordonneesId")
    @Mapping(target = "admin", source = "admin", qualifiedByName = "adminId")
    ClientDTO toDto(Client s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("coordonneesId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    CoordonneesDTO toDtoCoordonneesId(Coordonnees coordonnees);

    @Named("adminId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    AdminDTO toDtoAdminId(Admin admin);
}
