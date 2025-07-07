import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IVehicule } from 'app/entities/serviceVehicule/vehicule/vehicule.model';
import { VehiculeService } from 'app/entities/serviceVehicule/vehicule/service/vehicule.service';
import { TypeCamion } from 'app/entities/enumerations/type-camion.model';
import { CamionService } from '../service/camion.service';
import { ICamion } from '../camion.model';
import { CamionFormGroup, CamionFormService } from './camion-form.service';

@Component({
  selector: 'sc-camion-update',
  templateUrl: './camion-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CamionUpdateComponent implements OnInit {
  isSaving = false;
  camion: ICamion | null = null;
  typeCamionValues = Object.keys(TypeCamion);

  vehiculesCollection: IVehicule[] = [];

  protected camionService = inject(CamionService);
  protected camionFormService = inject(CamionFormService);
  protected vehiculeService = inject(VehiculeService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: CamionFormGroup = this.camionFormService.createCamionFormGroup();

  compareVehicule = (o1: IVehicule | null, o2: IVehicule | null): boolean => this.vehiculeService.compareVehicule(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ camion }) => {
      this.camion = camion;
      if (camion) {
        this.updateForm(camion);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const camion = this.camionFormService.getCamion(this.editForm);
    if (camion.id !== null) {
      this.subscribeToSaveResponse(this.camionService.update(camion));
    } else {
      this.subscribeToSaveResponse(this.camionService.create(camion));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICamion>>): void {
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

  protected updateForm(camion: ICamion): void {
    this.camion = camion;
    this.camionFormService.resetForm(this.editForm, camion);

    this.vehiculesCollection = this.vehiculeService.addVehiculeToCollectionIfMissing<IVehicule>(this.vehiculesCollection, camion.vehicule);
  }

  protected loadRelationshipsOptions(): void {
    this.vehiculeService
      .query({ filter: 'camion-is-null' })
      .pipe(map((res: HttpResponse<IVehicule[]>) => res.body ?? []))
      .pipe(
        map((vehicules: IVehicule[]) => this.vehiculeService.addVehiculeToCollectionIfMissing<IVehicule>(vehicules, this.camion?.vehicule)),
      )
      .subscribe((vehicules: IVehicule[]) => (this.vehiculesCollection = vehicules));
  }
}
