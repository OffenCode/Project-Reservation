import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IAdmin } from 'app/entities/admin/admin.model';
import { AdminService } from 'app/entities/admin/service/admin.service';
import { ProprietaireService } from '../service/proprietaire.service';
import { IProprietaire } from '../proprietaire.model';
import { ProprietaireFormGroup, ProprietaireFormService } from './proprietaire-form.service';

@Component({
  selector: 'sc-proprietaire-update',
  templateUrl: './proprietaire-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class ProprietaireUpdateComponent implements OnInit {
  isSaving = false;
  proprietaire: IProprietaire | null = null;

  usersSharedCollection: IUser[] = [];
  adminsSharedCollection: IAdmin[] = [];

  protected proprietaireService = inject(ProprietaireService);
  protected proprietaireFormService = inject(ProprietaireFormService);
  protected userService = inject(UserService);
  protected adminService = inject(AdminService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ProprietaireFormGroup = this.proprietaireFormService.createProprietaireFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareAdmin = (o1: IAdmin | null, o2: IAdmin | null): boolean => this.adminService.compareAdmin(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ proprietaire }) => {
      this.proprietaire = proprietaire;
      if (proprietaire) {
        this.updateForm(proprietaire);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const proprietaire = this.proprietaireFormService.getProprietaire(this.editForm);
    if (proprietaire.id !== null) {
      this.subscribeToSaveResponse(this.proprietaireService.update(proprietaire));
    } else {
      this.subscribeToSaveResponse(this.proprietaireService.create(proprietaire));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IProprietaire>>): void {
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

  protected updateForm(proprietaire: IProprietaire): void {
    this.proprietaire = proprietaire;
    this.proprietaireFormService.resetForm(this.editForm, proprietaire);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, proprietaire.user);
    this.adminsSharedCollection = this.adminService.addAdminToCollectionIfMissing<IAdmin>(this.adminsSharedCollection, proprietaire.admin);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.proprietaire?.user)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.adminService
      .query()
      .pipe(map((res: HttpResponse<IAdmin[]>) => res.body ?? []))
      .pipe(map((admins: IAdmin[]) => this.adminService.addAdminToCollectionIfMissing<IAdmin>(admins, this.proprietaire?.admin)))
      .subscribe((admins: IAdmin[]) => (this.adminsSharedCollection = admins));
  }
}
