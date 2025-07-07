import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IClient, NewClient } from '../client.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IClient for edit and NewClientFormGroupInput for create.
 */
type ClientFormGroupInput = IClient | PartialWithRequiredKeyOf<NewClient>;

type ClientFormDefaults = Pick<NewClient, 'id'>;

type ClientFormGroupContent = {
  id: FormControl<IClient['id'] | NewClient['id']>;
  ninea: FormControl<IClient['ninea']>;
  registreCommerce: FormControl<IClient['registreCommerce']>;
  adresse: FormControl<IClient['adresse']>;
  telephone: FormControl<IClient['telephone']>;
  user: FormControl<IClient['user']>;
  coordonneeActuelle: FormControl<IClient['coordonneeActuelle']>;
  admin: FormControl<IClient['admin']>;
};

export type ClientFormGroup = FormGroup<ClientFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ClientFormService {
  createClientFormGroup(client: ClientFormGroupInput = { id: null }): ClientFormGroup {
    const clientRawValue = {
      ...this.getFormDefaults(),
      ...client,
    };
    return new FormGroup<ClientFormGroupContent>({
      id: new FormControl(
        { value: clientRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      ninea: new FormControl(clientRawValue.ninea, {
        validators: [Validators.required],
      }),
      registreCommerce: new FormControl(clientRawValue.registreCommerce),
      adresse: new FormControl(clientRawValue.adresse),
      telephone: new FormControl(clientRawValue.telephone),
      user: new FormControl(clientRawValue.user, {
        validators: [Validators.required],
      }),
      coordonneeActuelle: new FormControl(clientRawValue.coordonneeActuelle),
      admin: new FormControl(clientRawValue.admin),
    });
  }

  getClient(form: ClientFormGroup): IClient | NewClient {
    return form.getRawValue() as IClient | NewClient;
  }

  resetForm(form: ClientFormGroup, client: ClientFormGroupInput): void {
    const clientRawValue = { ...this.getFormDefaults(), ...client };
    form.reset(
      {
        ...clientRawValue,
        id: { value: clientRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): ClientFormDefaults {
    return {
      id: null,
    };
  }
}
