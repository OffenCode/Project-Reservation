import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ICamion, NewCamion } from '../camion.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICamion for edit and NewCamionFormGroupInput for create.
 */
type CamionFormGroupInput = ICamion | PartialWithRequiredKeyOf<NewCamion>;

type CamionFormDefaults = Pick<NewCamion, 'id'>;

type CamionFormGroupContent = {
  id: FormControl<ICamion['id'] | NewCamion['id']>;
  nbEssieux: FormControl<ICamion['nbEssieux']>;
  longueur: FormControl<ICamion['longueur']>;
  hauteur: FormControl<ICamion['hauteur']>;
  type: FormControl<ICamion['type']>;
  vehicule: FormControl<ICamion['vehicule']>;
};

export type CamionFormGroup = FormGroup<CamionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CamionFormService {
  createCamionFormGroup(camion: CamionFormGroupInput = { id: null }): CamionFormGroup {
    const camionRawValue = {
      ...this.getFormDefaults(),
      ...camion,
    };
    return new FormGroup<CamionFormGroupContent>({
      id: new FormControl(
        { value: camionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      nbEssieux: new FormControl(camionRawValue.nbEssieux),
      longueur: new FormControl(camionRawValue.longueur),
      hauteur: new FormControl(camionRawValue.hauteur),
      type: new FormControl(camionRawValue.type),
      vehicule: new FormControl(camionRawValue.vehicule, {
        validators: [Validators.required],
      }),
    });
  }

  getCamion(form: CamionFormGroup): ICamion | NewCamion {
    return form.getRawValue() as ICamion | NewCamion;
  }

  resetForm(form: CamionFormGroup, camion: CamionFormGroupInput): void {
    const camionRawValue = { ...this.getFormDefaults(), ...camion };
    form.reset(
      {
        ...camionRawValue,
        id: { value: camionRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): CamionFormDefaults {
    return {
      id: null,
    };
  }
}
