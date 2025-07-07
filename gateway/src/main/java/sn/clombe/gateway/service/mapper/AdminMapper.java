package sn.clombe.gateway.service.mapper;

import org.mapstruct.*;
import sn.clombe.gateway.domain.Admin;
import sn.clombe.gateway.domain.User;
import sn.clombe.gateway.service.dto.AdminDTO;
import sn.clombe.gateway.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Admin} and its DTO {@link AdminDTO}.
 */
@Mapper(componentModel = "spring")
public interface AdminMapper extends EntityMapper<AdminDTO, Admin> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    AdminDTO toDto(Admin s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
