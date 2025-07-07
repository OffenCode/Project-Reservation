package sn.clombe.vehicule.service.mapper;

import static sn.clombe.vehicule.domain.VehiculeAsserts.*;
import static sn.clombe.vehicule.domain.VehiculeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VehiculeMapperTest {

    private VehiculeMapper vehiculeMapper;

    @BeforeEach
    void setUp() {
        vehiculeMapper = new VehiculeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getVehiculeSample1();
        var actual = vehiculeMapper.toEntity(vehiculeMapper.toDto(expected));
        assertVehiculeAllPropertiesEquals(expected, actual);
    }
}
