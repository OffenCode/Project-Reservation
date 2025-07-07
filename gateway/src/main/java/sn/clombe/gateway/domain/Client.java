package sn.clombe.gateway.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Client.
 */
@Table("client")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("ninea")
    private String ninea;

    @Column("registre_commerce")
    private Integer registreCommerce;

    @Column("adresse")
    private String adresse;

    @Column("telephone")
    private String telephone;

    @org.springframework.data.annotation.Transient
    private User user;

    @org.springframework.data.annotation.Transient
    private Coordonnees coordonneeActuelle;

    @org.springframework.data.annotation.Transient
    @JsonIgnoreProperties(value = { "user", "proprietaires", "clients" }, allowSetters = true)
    private Admin admin;

    @Column("user_id")
    private String userId;

    @Column("coordonnee_actuelle_id")
    private Long coordonneeActuelleId;

    @Column("admin_id")
    private Long adminId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Client id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNinea() {
        return this.ninea;
    }

    public Client ninea(String ninea) {
        this.setNinea(ninea);
        return this;
    }

    public void setNinea(String ninea) {
        this.ninea = ninea;
    }

    public Integer getRegistreCommerce() {
        return this.registreCommerce;
    }

    public Client registreCommerce(Integer registreCommerce) {
        this.setRegistreCommerce(registreCommerce);
        return this;
    }

    public void setRegistreCommerce(Integer registreCommerce) {
        this.registreCommerce = registreCommerce;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public Client adresse(String adresse) {
        this.setAdresse(adresse);
        return this;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public Client telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user != null ? user.getId() : null;
    }

    public Client user(User user) {
        this.setUser(user);
        return this;
    }

    public Coordonnees getCoordonneeActuelle() {
        return this.coordonneeActuelle;
    }

    public void setCoordonneeActuelle(Coordonnees coordonnees) {
        this.coordonneeActuelle = coordonnees;
        this.coordonneeActuelleId = coordonnees != null ? coordonnees.getId() : null;
    }

    public Client coordonneeActuelle(Coordonnees coordonnees) {
        this.setCoordonneeActuelle(coordonnees);
        return this;
    }

    public Admin getAdmin() {
        return this.admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
        this.adminId = admin != null ? admin.getId() : null;
    }

    public Client admin(Admin admin) {
        this.setAdmin(admin);
        return this;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String user) {
        this.userId = user;
    }

    public Long getCoordonneeActuelleId() {
        return this.coordonneeActuelleId;
    }

    public void setCoordonneeActuelleId(Long coordonnees) {
        this.coordonneeActuelleId = coordonnees;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public void setAdminId(Long admin) {
        this.adminId = admin;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Client)) {
            return false;
        }
        return getId() != null && getId().equals(((Client) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Client{" +
            "id=" + getId() +
            ", ninea='" + getNinea() + "'" +
            ", registreCommerce=" + getRegistreCommerce() +
            ", adresse='" + getAdresse() + "'" +
            ", telephone='" + getTelephone() + "'" +
            "}";
    }
}
