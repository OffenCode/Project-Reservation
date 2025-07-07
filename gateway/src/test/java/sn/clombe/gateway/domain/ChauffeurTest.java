package sn.clombe.gateway.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.gateway.domain.ChauffeurTestSamples.*;
import static sn.clombe.gateway.domain.ProprietaireTestSamples.*;

import org.junit.jupiter.api.Test;
import sn.clombe.gateway.web.rest.TestUtil;

class ChauffeurTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Chauffeur.class);
        Chauffeur chauffeur1 = getChauffeurSample1();
        Chauffeur chauffeur2 = new Chauffeur();
        assertThat(chauffeur1).isNotEqualTo(chauffeur2);

        chauffeur2.setId(chauffeur1.getId());
        assertThat(chauffeur1).isEqualTo(chauffeur2);

        chauffeur2 = getChauffeurSample2();
        assertThat(chauffeur1).isNotEqualTo(chauffeur2);
    }

    @Test
    void proprietaireTest() {
        Chauffeur chauffeur = getChauffeurRandomSampleGenerator();
        Proprietaire proprietaireBack = getProprietaireRandomSampleGenerator();

        chauffeur.setProprietaire(proprietaireBack);
        assertThat(chauffeur.getProprietaire()).isEqualTo(proprietaireBack);

        chauffeur.proprietaire(null);
        assertThat(chauffeur.getProprietaire()).isNull();
    }
}
