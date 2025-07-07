import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IChauffeur, NewChauffeur } from '../chauffeur.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IChauffeur for edit and NewChauffeurFormGroupInput for create.
 */
type ChauffeurFormGroupInput = IChauffeur | PartialWithRequiredKeyOf<NewChauffeur>;

type ChauffeurFormDefaults = Pick<NewChauffeur, 'id'>;

type ChauffeurFormGroupContent = {
  id: FormControl<IChauffeur['id'] | NewChauffeur['id']>;
  numeroPermis: FormControl<IChauffeur['numeroPermis']>;
  adresse: FormControl<IChauffeur['adresse']>;
  telephone: FormControl<IChauffeur['telephone']>;
  dateNaissance: FormControl<IChauffeur['dateNaissance']>;
  user: FormControl<IChauffeur['user']>;
  proprietaire: FormControl<IChauffeur['proprietaire']>;
};

export type ChauffeurFormGroup = FormGroup<ChauffeurFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ChauffeurFormService {
  createChauffeurFormGroup(chauffeur: ChauffeurFormGroupInput = { id: null }): ChauffeurFormGroup {
    const chauffeurRawValue = {
      ...this.getFormDefaults(),
      ...chauffeur,
    };
    return new FormGroup<ChauffeurFormGroupContent>({
      id: new FormControl(
        { value: chauffeurRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      numeroPermis: new FormControl(chauffeurRawValue.numeroPermis, {
        validators: [Validators.required],
      }),
      adresse: new FormControl(chauffeurRawValue.adresse),
      telephone: new FormControl(chauffeurRawValue.telephone),
      dateNaissance: new FormControl(chauffeurRawValue.dateNaissance),
      user: new FormControl(chauffeurRawValue.user, {
        validators: [Validators.required],
      }),
      proprietaire: new FormControl(chauffeurRawValue.proprietaire, {
        validators: [Validators.required],
      }),
    });
  }

  getChauffeur(form: ChauffeurFormGroup): IChauffeur | NewChauffeur {
    return form.getRawValue() as IChauffeur | NewChauffeur;
  }

  resetForm(form: ChauffeurFormGroup, chauffeur: ChauffeurFormGroupInput): void {
    const chauffeurRawValue = { ...this.getFormDefaults(), ...chauffeur };
    form.reset(
      {
        ...chauffeurRawValue,
        id: { value: chauffeurRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): ChauffeurFormDefaults {
    return {
      id: null,
    };
  }
}
