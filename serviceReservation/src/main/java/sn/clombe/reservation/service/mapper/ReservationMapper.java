package sn.clombe.reservation.service.mapper;

import org.mapstruct.*;
import sn.clombe.reservation.domain.Reservation;
import sn.clombe.reservation.domain.Zone;
import sn.clombe.reservation.service.dto.ReservationDTO;
import sn.clombe.reservation.service.dto.ZoneDTO;

/**
 * Mapper for the entity {@link Reservation} and its DTO {@link ReservationDTO}.
 */
@Mapper(componentModel = "spring")
public interface ReservationMapper extends EntityMapper<ReservationDTO, Reservation> {
    @Mapping(target = "zone", source = "zone", qualifiedByName = "zoneId")
    ReservationDTO toDto(Reservation s);

    @Named("zoneId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ZoneDTO toDtoZoneId(Zone zone);
}
