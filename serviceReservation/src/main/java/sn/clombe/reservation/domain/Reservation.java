package sn.clombe.reservation.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import sn.clombe.reservation.domain.enumeration.StatusReservation;

/**
 * A Reservation.
 */
@Entity
@Table(name = "reservation")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "prix", precision = 21, scale = 2, nullable = false)
    private BigDecimal prix;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusReservation status;

    @Column(name = "date_depat")
    private LocalDate dateDepat;

    @Column(name = "date_arrivee")
    private LocalDate dateArrivee;

    @Column(name = "heure_depart")
    private Integer heureDepart;

    @Column(name = "heure_arrivee")
    private Integer heureArrivee;

    @Column(name = "produit_id")
    private Long produitId;

    @Column(name = "vehicule_id")
    private Long vehiculeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "coordonnees", "reservations" }, allowSetters = true)
    private Zone zone;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Reservation id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrix() {
        return this.prix;
    }

    public Reservation prix(BigDecimal prix) {
        this.setPrix(prix);
        return this;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public StatusReservation getStatus() {
        return this.status;
    }

    public Reservation status(StatusReservation status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(StatusReservation status) {
        this.status = status;
    }

    public LocalDate getDateDepat() {
        return this.dateDepat;
    }

    public Reservation dateDepat(LocalDate dateDepat) {
        this.setDateDepat(dateDepat);
        return this;
    }

    public void setDateDepat(LocalDate dateDepat) {
        this.dateDepat = dateDepat;
    }

    public LocalDate getDateArrivee() {
        return this.dateArrivee;
    }

    public Reservation dateArrivee(LocalDate dateArrivee) {
        this.setDateArrivee(dateArrivee);
        return this;
    }

    public void setDateArrivee(LocalDate dateArrivee) {
        this.dateArrivee = dateArrivee;
    }

    public Integer getHeureDepart() {
        return this.heureDepart;
    }

    public Reservation heureDepart(Integer heureDepart) {
        this.setHeureDepart(heureDepart);
        return this;
    }

    public void setHeureDepart(Integer heureDepart) {
        this.heureDepart = heureDepart;
    }

    public Integer getHeureArrivee() {
        return this.heureArrivee;
    }

    public Reservation heureArrivee(Integer heureArrivee) {
        this.setHeureArrivee(heureArrivee);
        return this;
    }

    public void setHeureArrivee(Integer heureArrivee) {
        this.heureArrivee = heureArrivee;
    }

    public Long getProduitId() {
        return this.produitId;
    }

    public Reservation produitId(Long produitId) {
        this.setProduitId(produitId);
        return this;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public Long getVehiculeId() {
        return this.vehiculeId;
    }

    public Reservation vehiculeId(Long vehiculeId) {
        this.setVehiculeId(vehiculeId);
        return this;
    }

    public void setVehiculeId(Long vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public Zone getZone() {
        return this.zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public Reservation zone(Zone zone) {
        this.setZone(zone);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reservation)) {
            return false;
        }
        return getId() != null && getId().equals(((Reservation) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Reservation{" +
            "id=" + getId() +
            ", prix=" + getPrix() +
            ", status='" + getStatus() + "'" +
            ", dateDepat='" + getDateDepat() + "'" +
            ", dateArrivee='" + getDateArrivee() + "'" +
            ", heureDepart=" + getHeureDepart() +
            ", heureArrivee=" + getHeureArrivee() +
            ", produitId=" + getProduitId() +
            ", vehiculeId=" + getVehiculeId() +
            "}";
    }
}
