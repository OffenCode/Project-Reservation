import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IVehicule, NewVehicule } from '../vehicule.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IVehicule for edit and NewVehiculeFormGroupInput for create.
 */
type VehiculeFormGroupInput = IVehicule | PartialWithRequiredKeyOf<NewVehicule>;

type VehiculeFormDefaults = Pick<NewVehicule, 'id' | 'aGps'>;

type VehiculeFormGroupContent = {
  id: FormControl<IVehicule['id'] | NewVehicule['id']>;
  matricule: FormControl<IVehicule['matricule']>;
  marque: FormControl<IVehicule['marque']>;
  annee: FormControl<IVehicule['annee']>;
  proprietaireId: FormControl<IVehicule['proprietaireId']>;
  status: FormControl<IVehicule['status']>;
  etat: FormControl<IVehicule['etat']>;
  aGps: FormControl<IVehicule['aGps']>;
  coordonneeActuelle: FormControl<IVehicule['coordonneeActuelle']>;
};

export type VehiculeFormGroup = FormGroup<VehiculeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class VehiculeFormService {
  createVehiculeFormGroup(vehicule: VehiculeFormGroupInput = { id: null }): VehiculeFormGroup {
    const vehiculeRawValue = {
      ...this.getFormDefaults(),
      ...vehicule,
    };
    return new FormGroup<VehiculeFormGroupContent>({
      id: new FormControl(
        { value: vehiculeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      matricule: new FormControl(vehiculeRawValue.matricule, {
        validators: [Validators.required],
      }),
      marque: new FormControl(vehiculeRawValue.marque),
      annee: new FormControl(vehiculeRawValue.annee),
      proprietaireId: new FormControl(vehiculeRawValue.proprietaireId),
      status: new FormControl(vehiculeRawValue.status),
      etat: new FormControl(vehiculeRawValue.etat),
      aGps: new FormControl(vehiculeRawValue.aGps),
      coordonneeActuelle: new FormControl(vehiculeRawValue.coordonneeActuelle),
    });
  }

  getVehicule(form: VehiculeFormGroup): IVehicule | NewVehicule {
    return form.getRawValue() as IVehicule | NewVehicule;
  }

  resetForm(form: VehiculeFormGroup, vehicule: VehiculeFormGroupInput): void {
    const vehiculeRawValue = { ...this.getFormDefaults(), ...vehicule };
    form.reset(
      {
        ...vehiculeRawValue,
        id: { value: vehiculeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): VehiculeFormDefaults {
    return {
      id: null,
      aGps: false,
    };
  }
}
