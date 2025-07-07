import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICoordonnees } from 'app/entities/serviceVehicule/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/serviceVehicule/coordonnees/service/coordonnees.service';
import { Status } from 'app/entities/enumerations/status.model';
import { EtatVehicule } from 'app/entities/enumerations/etat-vehicule.model';
import { VehiculeService } from '../service/vehicule.service';
import { IVehicule } from '../vehicule.model';
import { VehiculeFormGroup, VehiculeFormService } from './vehicule-form.service';

@Component({
  selector: 'sc-vehicule-update',
  templateUrl: './vehicule-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class VehiculeUpdateComponent implements OnInit {
  isSaving = false;
  vehicule: IVehicule | null = null;
  statusValues = Object.keys(Status);
  etatVehiculeValues = Object.keys(EtatVehicule);

  coordonneeActuellesCollection: ICoordonnees[] = [];

  protected vehiculeService = inject(VehiculeService);
  protected vehiculeFormService = inject(VehiculeFormService);
  protected coordonneesService = inject(CoordonneesService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: VehiculeFormGroup = this.vehiculeFormService.createVehiculeFormGroup();

  compareCoordonnees = (o1: ICoordonnees | null, o2: ICoordonnees | null): boolean => this.coordonneesService.compareCoordonnees(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ vehicule }) => {
      this.vehicule = vehicule;
      if (vehicule) {
        this.updateForm(vehicule);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const vehicule = this.vehiculeFormService.getVehicule(this.editForm);
    if (vehicule.id !== null) {
      this.subscribeToSaveResponse(this.vehiculeService.update(vehicule));
    } else {
      this.subscribeToSaveResponse(this.vehiculeService.create(vehicule));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IVehicule>>): void {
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

  protected updateForm(vehicule: IVehicule): void {
    this.vehicule = vehicule;
    this.vehiculeFormService.resetForm(this.editForm, vehicule);

    this.coordonneeActuellesCollection = this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(
      this.coordonneeActuellesCollection,
      vehicule.coordonneeActuelle,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.coordonneesService
      .query({ filter: 'vehicule-is-null' })
      .pipe(map((res: HttpResponse<ICoordonnees[]>) => res.body ?? []))
      .pipe(
        map((coordonnees: ICoordonnees[]) =>
          this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(coordonnees, this.vehicule?.coordonneeActuelle),
        ),
      )
      .subscribe((coordonnees: ICoordonnees[]) => (this.coordonneeActuellesCollection = coordonnees));
  }
}
