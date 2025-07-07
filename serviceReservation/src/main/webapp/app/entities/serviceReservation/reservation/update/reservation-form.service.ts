import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IReservation, NewReservation } from '../reservation.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IReservation for edit and NewReservationFormGroupInput for create.
 */
type ReservationFormGroupInput = IReservation | PartialWithRequiredKeyOf<NewReservation>;

type ReservationFormDefaults = Pick<NewReservation, 'id'>;

type ReservationFormGroupContent = {
  id: FormControl<IReservation['id'] | NewReservation['id']>;
  prix: FormControl<IReservation['prix']>;
  status: FormControl<IReservation['status']>;
  dateDepat: FormControl<IReservation['dateDepat']>;
  dateArrivee: FormControl<IReservation['dateArrivee']>;
  heureDepart: FormControl<IReservation['heureDepart']>;
  heureArrivee: FormControl<IReservation['heureArrivee']>;
  produitId: FormControl<IReservation['produitId']>;
  vehiculeId: FormControl<IReservation['vehiculeId']>;
  zone: FormControl<IReservation['zone']>;
};

export type ReservationFormGroup = FormGroup<ReservationFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ReservationFormService {
  createReservationFormGroup(reservation: ReservationFormGroupInput = { id: null }): ReservationFormGroup {
    const reservationRawValue = {
      ...this.getFormDefaults(),
      ...reservation,
    };
    return new FormGroup<ReservationFormGroupContent>({
      id: new FormControl(
        { value: reservationRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      prix: new FormControl(reservationRawValue.prix, {
        validators: [Validators.required, Validators.min(0)],
      }),
      status: new FormControl(reservationRawValue.status),
      dateDepat: new FormControl(reservationRawValue.dateDepat),
      dateArrivee: new FormControl(reservationRawValue.dateArrivee),
      heureDepart: new FormControl(reservationRawValue.heureDepart),
      heureArrivee: new FormControl(reservationRawValue.heureArrivee),
      produitId: new FormControl(reservationRawValue.produitId),
      vehiculeId: new FormControl(reservationRawValue.vehiculeId),
      zone: new FormControl(reservationRawValue.zone),
    });
  }

  getReservation(form: ReservationFormGroup): IReservation | NewReservation {
    return form.getRawValue() as IReservation | NewReservation;
  }

  resetForm(form: ReservationFormGroup, reservation: ReservationFormGroupInput): void {
    const reservationRawValue = { ...this.getFormDefaults(), ...reservation };
    form.reset(
      {
        ...reservationRawValue,
        id: { value: reservationRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): ReservationFormDefaults {
    return {
      id: null,
    };
  }
}
