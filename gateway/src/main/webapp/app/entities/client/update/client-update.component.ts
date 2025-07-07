import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { ICoordonnees } from 'app/entities/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/coordonnees/service/coordonnees.service';
import { IAdmin } from 'app/entities/admin/admin.model';
import { AdminService } from 'app/entities/admin/service/admin.service';
import { ClientService } from '../service/client.service';
import { IClient } from '../client.model';
import { ClientFormGroup, ClientFormService } from './client-form.service';

@Component({
  selector: 'sc-client-update',
  templateUrl: './client-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class ClientUpdateComponent implements OnInit {
  isSaving = false;
  client: IClient | null = null;

  usersSharedCollection: IUser[] = [];
  coordonneeActuellesCollection: ICoordonnees[] = [];
  adminsSharedCollection: IAdmin[] = [];

  protected clientService = inject(ClientService);
  protected clientFormService = inject(ClientFormService);
  protected userService = inject(UserService);
  protected coordonneesService = inject(CoordonneesService);
  protected adminService = inject(AdminService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ClientFormGroup = this.clientFormService.createClientFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareCoordonnees = (o1: ICoordonnees | null, o2: ICoordonnees | null): boolean => this.coordonneesService.compareCoordonnees(o1, o2);

  compareAdmin = (o1: IAdmin | null, o2: IAdmin | null): boolean => this.adminService.compareAdmin(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ client }) => {
      this.client = client;
      if (client) {
        this.updateForm(client);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const client = this.clientFormService.getClient(this.editForm);
    if (client.id !== null) {
      this.subscribeToSaveResponse(this.clientService.update(client));
    } else {
      this.subscribeToSaveResponse(this.clientService.create(client));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IClient>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(client: IClient): void {
    this.client = client;
    this.clientFormService.resetForm(this.editForm, client);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, client.user);
    this.coordonneeActuellesCollection = this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(
      this.coordonneeActuellesCollection,
      client.coordonneeActuelle,
    );
    this.adminsSharedCollection = this.adminService.addAdminToCollectionIfMissing<IAdmin>(this.adminsSharedCollection, client.admin);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.client?.user)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.coordonneesService
      .query({ filter: 'client-is-null' })
      .pipe(map((res: HttpResponse<ICoordonnees[]>) => res.body ?? []))
      .pipe(
        map((coordonnees: ICoordonnees[]) =>
          this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(coordonnees, this.client?.coordonneeActuelle),
        ),
      )
      .subscribe((coordonnees: ICoordonnees[]) => (this.coordonneeActuellesCollection = coordonnees));

    this.adminService
      .query()
      .pipe(map((res: HttpResponse<IAdmin[]>) => res.body ?? []))
      .pipe(map((admins: IAdmin[]) => this.adminService.addAdminToCollectionIfMissing<IAdmin>(admins, this.client?.admin)))
      .subscribe((admins: IAdmin[]) => (this.adminsSharedCollection = admins));
  }
}
