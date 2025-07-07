import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IProprietaire } from 'app/entities/proprietaire/proprietaire.model';
import { ProprietaireService } from 'app/entities/proprietaire/service/proprietaire.service';
import { ChauffeurService } from '../service/chauffeur.service';
import { IChauffeur } from '../chauffeur.model';
import { ChauffeurFormGroup, ChauffeurFormService } from './chauffeur-form.service';

@Component({
  selector: 'sc-chauffeur-update',
  templateUrl: './chauffeur-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class ChauffeurUpdateComponent implements OnInit {
  isSaving = false;
  chauffeur: IChauffeur | null = null;

  usersSharedCollection: IUser[] = [];
  proprietairesSharedCollection: IProprietaire[] = [];

  protected chauffeurService = inject(ChauffeurService);
  protected chauffeurFormService = inject(ChauffeurFormService);
  protected userService = inject(UserService);
  protected proprietaireService = inject(ProprietaireService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ChauffeurFormGroup = this.chauffeurFormService.createChauffeurFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareProprietaire = (o1: IProprietaire | null, o2: IProprietaire | null): boolean =>
    this.proprietaireService.compareProprietaire(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ chauffeur }) => {
      this.chauffeur = chauffeur;
      if (chauffeur) {
        this.updateForm(chauffeur);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const chauffeur = this.chauffeurFormService.getChauffeur(this.editForm);
    if (chauffeur.id !== null) {
      this.subscribeToSaveResponse(this.chauffeurService.update(chauffeur));
    } else {
      this.subscribeToSaveResponse(this.chauffeurService.create(chauffeur));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IChauffeur>>): void {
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

  protected updateForm(chauffeur: IChauffeur): void {
    this.chauffeur = chauffeur;
    this.chauffeurFormService.resetForm(this.editForm, chauffeur);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, chauffeur.user);
    this.proprietairesSharedCollection = this.proprietaireService.addProprietaireToCollectionIfMissing<IProprietaire>(
      this.proprietairesSharedCollection,
      chauffeur.proprietaire,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.chauffeur?.user)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));

    this.proprietaireService
      .query()
      .pipe(map((res: HttpResponse<IProprietaire[]>) => res.body ?? []))
      .pipe(
        map((proprietaires: IProprietaire[]) =>
          this.proprietaireService.addProprietaireToCollectionIfMissing<IProprietaire>(proprietaires, this.chauffeur?.proprietaire),
        ),
      )
      .subscribe((proprietaires: IProprietaire[]) => (this.proprietairesSharedCollection = proprietaires));
  }
}
