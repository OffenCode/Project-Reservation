package sn.clombe.reservation.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.clombe.reservation.web.rest.TestUtil;

class CoordonneesDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CoordonneesDTO.class);
        CoordonneesDTO coordonneesDTO1 = new CoordonneesDTO();
        coordonneesDTO1.setId(1L);
        CoordonneesDTO coordonneesDTO2 = new CoordonneesDTO();
        assertThat(coordonneesDTO1).isNotEqualTo(coordonneesDTO2);
        coordonneesDTO2.setId(coordonneesDTO1.getId());
        assertThat(coordonneesDTO1).isEqualTo(coordonneesDTO2);
        coordonneesDTO2.setId(2L);
        assertThat(coordonneesDTO1).isNotEqualTo(coordonneesDTO2);
        coordonneesDTO1.setId(null);
        assertThat(coordonneesDTO1).isNotEqualTo(coordonneesDTO2);
    }
}
