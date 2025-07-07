package sn.clombe.gateway.service.mapper;

import static sn.clombe.gateway.domain.ChauffeurAsserts.*;
import static sn.clombe.gateway.domain.ChauffeurTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChauffeurMapperTest {

    private ChauffeurMapper chauffeurMapper;

    @BeforeEach
    void setUp() {
        chauffeurMapper = new ChauffeurMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getChauffeurSample1();
        var actual = chauffeurMapper.toEntity(chauffeurMapper.toDto(expected));
        assertChauffeurAllPropertiesEquals(expected, actual);
    }
}
