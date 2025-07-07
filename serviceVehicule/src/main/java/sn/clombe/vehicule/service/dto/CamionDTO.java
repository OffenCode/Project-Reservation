package sn.clombe.vehicule.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import sn.clombe.vehicule.domain.enumeration.TypeCamion;

/**
 * A DTO for the {@link sn.clombe.vehicule.domain.Camion} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CamionDTO implements Serializable {

    private Long id;

    private Integer nbEssieux;

    private Integer longueur;

    private Integer hauteur;

    private TypeCamion type;

    @NotNull
    private VehiculeDTO vehicule;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNbEssieux() {
        return nbEssieux;
    }

    public void setNbEssieux(Integer nbEssieux) {
        this.nbEssieux = nbEssieux;
    }

    public Integer getLongueur() {
        return longueur;
    }

    public void setLongueur(Integer longueur) {
        this.longueur = longueur;
    }

    public Integer getHauteur() {
        return hauteur;
    }

    public void setHauteur(Integer hauteur) {
        this.hauteur = hauteur;
    }

    public TypeCamion getType() {
        return type;
    }

    public void setType(TypeCamion type) {
        this.type = type;
    }

    public VehiculeDTO getVehicule() {
        return vehicule;
    }

    public void setVehicule(VehiculeDTO vehicule) {
        this.vehicule = vehicule;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CamionDTO)) {
            return false;
        }

        CamionDTO camionDTO = (CamionDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, camionDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CamionDTO{" +
            "id=" + getId() +
            ", nbEssieux=" + getNbEssieux() +
            ", longueur=" + getLongueur() +
            ", hauteur=" + getHauteur() +
            ", type='" + getType() + "'" +
            ", vehicule=" + getVehicule() +
            "}";
    }
}
