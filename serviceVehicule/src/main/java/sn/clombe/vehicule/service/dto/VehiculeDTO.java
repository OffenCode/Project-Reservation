package sn.clombe.vehicule.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.clombe.vehicule.domain.enumeration.EtatVehicule;
import sn.clombe.vehicule.domain.enumeration.Status;

/**
 * A DTO for the {@link sn.clombe.vehicule.domain.Vehicule} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class VehiculeDTO implements Serializable {

    private Long id;

    @NotNull
    private String matricule;

    private String marque;

    private Integer annee;

    private Long proprietaireId;

    private Status status;

    private EtatVehicule etat;

    private Boolean aGps;

    private CoordonneesDTO coordonneeActuelle;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }

    public Long getProprietaireId() {
        return proprietaireId;
    }

    public void setProprietaireId(Long proprietaireId) {
        this.proprietaireId = proprietaireId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public EtatVehicule getEtat() {
        return etat;
    }

    public void setEtat(EtatVehicule etat) {
        this.etat = etat;
    }

    public Boolean getaGps() {
        return aGps;
    }

    public void setaGps(Boolean aGps) {
        this.aGps = aGps;
    }

    public CoordonneesDTO getCoordonneeActuelle() {
        return coordonneeActuelle;
    }

    public void setCoordonneeActuelle(CoordonneesDTO coordonneeActuelle) {
        this.coordonneeActuelle = coordonneeActuelle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VehiculeDTO)) {
            return false;
        }

        VehiculeDTO vehiculeDTO = (VehiculeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, vehiculeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "VehiculeDTO{" +
            "id=" + getId() +
            ", matricule='" + getMatricule() + "'" +
            ", marque='" + getMarque() + "'" +
            ", annee=" + getAnnee() +
            ", proprietaireId=" + getProprietaireId() +
            ", status='" + getStatus() + "'" +
            ", etat='" + getEtat() + "'" +
            ", aGps='" + getaGps() + "'" +
            ", coordonneeActuelle=" + getCoordonneeActuelle() +
            "}";
    }
}
