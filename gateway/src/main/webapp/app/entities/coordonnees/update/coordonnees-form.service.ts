import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';
import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ICoordonnees, NewCoordonnees } from '../coordonnees.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICoordonnees for edit and NewCoordonneesFormGroupInput for create.
 */
type CoordonneesFormGroupInput = ICoordonnees | PartialWithRequiredKeyOf<NewCoordonnees>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ICoordonnees | NewCoordonnees> = Omit<T, 'timestamp'> & {
  timestamp?: string | null;
};

type CoordonneesFormRawValue = FormValueOf<ICoordonnees>;

type NewCoordonneesFormRawValue = FormValueOf<NewCoordonnees>;

type CoordonneesFormDefaults = Pick<NewCoordonnees, 'id' | 'timestamp'>;

type CoordonneesFormGroupContent = {
  id: FormControl<CoordonneesFormRawValue['id'] | NewCoordonnees['id']>;
  latitude: FormControl<CoordonneesFormRawValue['latitude']>;
  longitude: FormControl<CoordonneesFormRawValue['longitude']>;
  timestamp: FormControl<CoordonneesFormRawValue['timestamp']>;
};

export type CoordonneesFormGroup = FormGroup<CoordonneesFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CoordonneesFormService {
  createCoordonneesFormGroup(coordonnees: CoordonneesFormGroupInput = { id: null }): CoordonneesFormGroup {
    const coordonneesRawValue = this.convertCoordonneesToCoordonneesRawValue({
      ...this.getFormDefaults(),
      ...coordonnees,
    });
    return new FormGroup<CoordonneesFormGroupContent>({
      id: new FormControl(
        { value: coordonneesRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      latitude: new FormControl(coordonneesRawValue.latitude),
      longitude: new FormControl(coordonneesRawValue.longitude),
      timestamp: new FormControl(coordonneesRawValue.timestamp),
    });
  }

  getCoordonnees(form: CoordonneesFormGroup): ICoordonnees | NewCoordonnees {
    return this.convertCoordonneesRawValueToCoordonnees(form.getRawValue() as CoordonneesFormRawValue | NewCoordonneesFormRawValue);
  }

  resetForm(form: CoordonneesFormGroup, coordonnees: CoordonneesFormGroupInput): void {
    const coordonneesRawValue = this.convertCoordonneesToCoordonneesRawValue({ ...this.getFormDefaults(), ...coordonnees });
    form.reset(
      {
        ...coordonneesRawValue,
        id: { value: coordonneesRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): CoordonneesFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      timestamp: currentTime,
    };
  }

  private convertCoordonneesRawValueToCoordonnees(
    rawCoordonnees: CoordonneesFormRawValue | NewCoordonneesFormRawValue,
  ): ICoordonnees | NewCoordonnees {
    return {
      ...rawCoordonnees,
      timestamp: dayjs(rawCoordonnees.timestamp, DATE_TIME_FORMAT),
    };
  }

  private convertCoordonneesToCoordonneesRawValue(
    coordonnees: ICoordonnees | (Partial<NewCoordonnees> & CoordonneesFormDefaults),
  ): CoordonneesFormRawValue | PartialWithRequiredKeyOf<NewCoordonneesFormRawValue> {
    return {
      ...coordonnees,
      timestamp: coordonnees.timestamp ? coordonnees.timestamp.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
