package sn.clombe.gateway.service.mapper;

import org.mapstruct.*;
import sn.clombe.gateway.domain.Admin;
import sn.clombe.gateway.domain.Proprietaire;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.service.dto.AdminDTO;
import sn.clombe.gateway.service.dto.ProprietaireDTO;
import sn.clombe.gateway.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Proprietaire} and its DTO {@link ProprietaireDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProprietaireMapper extends EntityMapper<ProprietaireDTO, Proprietaire> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "admin", source = "admin", qualifiedByName = "adminId")
    ProprietaireDTO toDto(Proprietaire s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("adminId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    AdminDTO toDtoAdminId(Admin admin);
}
