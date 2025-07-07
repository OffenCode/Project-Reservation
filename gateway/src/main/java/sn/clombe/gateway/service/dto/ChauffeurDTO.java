package sn.clombe.gateway.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link sn.clombe.gateway.domain.Chauffeur} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ChauffeurDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String numeroPermis;

    private String adresse;

    private String telephone;

    private LocalDate dateNaissance;

    @NotNull
    private UserDTO user;

    @NotNull
    private ProprietaireDTO proprietaire;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroPermis() {
        return numeroPermis;
    }

    public void setNumeroPermis(String numeroPermis) {
        this.numeroPermis = numeroPermis;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public ProprietaireDTO getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(ProprietaireDTO proprietaire) {
        this.proprietaire = proprietaire;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChauffeurDTO)) {
            return false;
        }

        ChauffeurDTO chauffeurDTO = (ChauffeurDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, chauffeurDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ChauffeurDTO{" +
            "id=" + getId() +
            ", numeroPermis='" + getNumeroPermis() + "'" +
            ", adresse='" + getAdresse() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", dateNaissance='" + getDateNaissance() + "'" +
            ", user=" + getUser() +
            ", proprietaire=" + getProprietaire() +
            "}";
    }
}
