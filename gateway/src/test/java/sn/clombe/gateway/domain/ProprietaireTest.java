package sn.clombe.gateway.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.clombe.gateway.domain.AdminTestSamples.*;
import static sn.clombe.gateway.domain.ChauffeurTestSamples.*;
import static sn.clombe.gateway.domain.ProprietaireTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.clombe.gateway.web.rest.TestUtil;

class ProprietaireTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Proprietaire.class);
        Proprietaire proprietaire1 = getProprietaireSample1();
        Proprietaire proprietaire2 = new Proprietaire();
        assertThat(proprietaire1).isNotEqualTo(proprietaire2);

        proprietaire2.setId(proprietaire1.getId());
        assertThat(proprietaire1).isEqualTo(proprietaire2);

        proprietaire2 = getProprietaireSample2();
        assertThat(proprietaire1).isNotEqualTo(proprietaire2);
    }

    @Test
    void chauffeurTest() {
        Proprietaire proprietaire = getProprietaireRandomSampleGenerator();
        Chauffeur chauffeurBack = getChauffeurRandomSampleGenerator();

        proprietaire.addChauffeur(chauffeurBack);
        assertThat(proprietaire.getChauffeurs()).containsOnly(chauffeurBack);
        assertThat(chauffeurBack.getProprietaire()).isEqualTo(proprietaire);

        proprietaire.removeChauffeur(chauffeurBack);
        assertThat(proprietaire.getChauffeurs()).doesNotContain(chauffeurBack);
        assertThat(chauffeurBack.getProprietaire()).isNull();

        proprietaire.chauffeurs(new HashSet<>(Set.of(chauffeurBack)));
        assertThat(proprietaire.getChauffeurs()).containsOnly(chauffeurBack);
        assertThat(chauffeurBack.getProprietaire()).isEqualTo(proprietaire);

        proprietaire.setChauffeurs(new HashSet<>());
        assertThat(proprietaire.getChauffeurs()).doesNotContain(chauffeurBack);
        assertThat(chauffeurBack.getProprietaire()).isNull();
    }

    @Test
    void adminTest() {
        Proprietaire proprietaire = getProprietaireRandomSampleGenerator();
        Admin adminBack = getAdminRandomSampleGenerator();

        proprietaire.setAdmin(adminBack);
        assertThat(proprietaire.getAdmin()).isEqualTo(adminBack);

        proprietaire.admin(null);
        assertThat(proprietaire.getAdmin()).isNull();
    }
}
