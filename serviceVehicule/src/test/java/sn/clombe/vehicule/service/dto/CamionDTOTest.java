package sn.clombe.vehicule.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.clombe.vehicule.web.rest.TestUtil;

class CamionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CamionDTO.class);
        CamionDTO camionDTO1 = new CamionDTO();
        camionDTO1.setId(1L);
        CamionDTO camionDTO2 = new CamionDTO();
        assertThat(camionDTO1).isNotEqualTo(camionDTO2);
        camionDTO2.setId(camionDTO1.getId());
        assertThat(camionDTO1).isEqualTo(camionDTO2);
        camionDTO2.setId(2L);
        assertThat(camionDTO1).isNotEqualTo(camionDTO2);
        camionDTO1.setId(null);
        assertThat(camionDTO1).isNotEqualTo(camionDTO2);
    }
}
