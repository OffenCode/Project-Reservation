package sn.clombe.gateway.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link sn.clombe.gateway.domain.Client} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ClientDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String ninea;

    private Integer registreCommerce;

    private String adresse;

    private String telephone;

    @NotNull
    private UserDTO user;

    private CoordonneesDTO coordonneeActuelle;

    private AdminDTO admin;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNinea() {
        return ninea;
    }

    public void setNinea(String ninea) {
        this.ninea = ninea;
    }

    public Integer getRegistreCommerce() {
        return registreCommerce;
    }

    public void setRegistreCommerce(Integer registreCommerce) {
        this.registreCommerce = registreCommerce;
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

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public CoordonneesDTO getCoordonneeActuelle() {
        return coordonneeActuelle;
    }

    public void setCoordonneeActuelle(CoordonneesDTO coordonneeActuelle) {
        this.coordonneeActuelle = coordonneeActuelle;
    }

    public AdminDTO getAdmin() {
        return admin;
    }

    public void setAdmin(AdminDTO admin) {
        this.admin = admin;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ClientDTO)) {
            return false;
        }

        ClientDTO clientDTO = (ClientDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, clientDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ClientDTO{" +
            "id=" + getId() +
            ", ninea='" + getNinea() + "'" +
            ", registreCommerce=" + getRegistreCommerce() +
            ", adresse='" + getAdresse() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", user=" + getUser() +
            ", coordonneeActuelle=" + getCoordonneeActuelle() +
            ", admin=" + getAdmin() +
            "}";
    }
}
