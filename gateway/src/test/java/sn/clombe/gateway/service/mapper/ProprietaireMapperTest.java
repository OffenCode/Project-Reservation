package sn.clombe.gateway.service.mapper;

import static sn.clombe.gateway.domain.ProprietaireAsserts.*;
import static sn.clombe.gateway.domain.ProprietaireTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProprietaireMapperTest {

    private ProprietaireMapper proprietaireMapper;

    @BeforeEach
    void setUp() {
        proprietaireMapper = new ProprietaireMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProprietaireSample1();
        var actual = proprietaireMapper.toEntity(proprietaireMapper.toDto(expected));
        assertProprietaireAllPropertiesEquals(expected, actual);
    }
}
