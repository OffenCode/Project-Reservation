package sn.clombe.gateway.service.mapper;

import static sn.clombe.gateway.domain.CoordonneesAsserts.*;
import static sn.clombe.gateway.domain.CoordonneesTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CoordonneesMapperTest {

    private CoordonneesMapper coordonneesMapper;

    @BeforeEach
    void setUp() {
        coordonneesMapper = new CoordonneesMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCoordonneesSample1();
        var actual = coordonneesMapper.toEntity(coordonneesMapper.toDto(expected));
        assertCoordonneesAllPropertiesEquals(expected, actual);
    }
}
