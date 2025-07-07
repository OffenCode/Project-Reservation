package sn.clombe.vehicule.service.mapper;

import static sn.clombe.vehicule.domain.CamionAsserts.*;
import static sn.clombe.vehicule.domain.CamionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CamionMapperTest {

    private CamionMapper camionMapper;

    @BeforeEach
    void setUp() {
        camionMapper = new CamionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCamionSample1();
        var actual = camionMapper.toEntity(camionMapper.toDto(expected));
        assertCamionAllPropertiesEquals(expected, actual);
    }
}
