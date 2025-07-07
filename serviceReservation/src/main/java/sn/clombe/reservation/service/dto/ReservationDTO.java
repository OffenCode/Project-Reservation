package sn.clombe.reservation.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import sn.clombe.reservation.domain.enumeration.StatusReservation;

/**
 * A DTO for the {@link sn.clombe.reservation.domain.Reservation} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ReservationDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal prix;

    private StatusReservation status;

    private LocalDate dateDepat;

    private LocalDate dateArrivee;

    private Integer heureDepart;

    private Integer heureArrivee;

    private Long produitId;

    private Long vehiculeId;

    private ZoneDTO zone;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public StatusReservation getStatus() {
        return status;
    }

    public void setStatus(StatusReservation status) {
        this.status = status;
    }

    public LocalDate getDateDepat() {
        return dateDepat;
    }

    public void setDateDepat(LocalDate dateDepat) {
        this.dateDepat = dateDepat;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public void setDateArrivee(LocalDate dateArrivee) {
        this.dateArrivee = dateArrivee;
    }

    public Integer getHeureDepart() {
        return heureDepart;
    }

    public void setHeureDepart(Integer heureDepart) {
        this.heureDepart = heureDepart;
    }

    public Integer getHeureArrivee() {
        return heureArrivee;
    }

    public void setHeureArrivee(Integer heureArrivee) {
        this.heureArrivee = heureArrivee;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public Long getVehiculeId() {
        return vehiculeId;
    }

    public void setVehiculeId(Long vehiculeId) {
        this.vehiculeId = vehiculeId;
    }

    public ZoneDTO getZone() {
        return zone;
    }

    public void setZone(ZoneDTO zone) {
        this.zone = zone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReservationDTO)) {
            return false;
        }

        ReservationDTO reservationDTO = (ReservationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, reservationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ReservationDTO{" +
            "id=" + getId() +
            ", prix=" + getPrix() +
            ", status='" + getStatus() + "'" +
            ", dateDepat='" + getDateDepat() + "'" +
            ", dateArrivee='" + getDateArrivee() + "'" +
            ", heureDepart=" + getHeureDepart() +
            ", heureArrivee=" + getHeureArrivee() +
            ", produitId=" + getProduitId() +
            ", vehiculeId=" + getVehiculeId() +
            ", zone=" + getZone() +
            "}";
    }
}
