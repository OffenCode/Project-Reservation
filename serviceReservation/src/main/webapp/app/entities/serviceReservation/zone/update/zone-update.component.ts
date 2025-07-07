import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICoordonnees } from 'app/entities/serviceReservation/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/serviceReservation/coordonnees/service/coordonnees.service';
import { IZone } from '../zone.model';
import { ZoneService } from '../service/zone.service';
import { ZoneFormGroup, ZoneFormService } from './zone-form.service';

@Component({
  selector: 'sc-zone-update',
  templateUrl: './zone-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class ZoneUpdateComponent implements OnInit {
  isSaving = false;
  zone: IZone | null = null;

  coordonneesCollection: ICoordonnees[] = [];

  protected zoneService = inject(ZoneService);
  protected zoneFormService = inject(ZoneFormService);
  protected coordonneesService = inject(CoordonneesService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ZoneFormGroup = this.zoneFormService.createZoneFormGroup();

  compareCoordonnees = (o1: ICoordonnees | null, o2: ICoordonnees | null): boolean => this.coordonneesService.compareCoordonnees(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ zone }) => {
      this.zone = zone;
      if (zone) {
        this.updateForm(zone);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const zone = this.zoneFormService.getZone(this.editForm);
    if (zone.id !== null) {
      this.subscribeToSaveResponse(this.zoneService.update(zone));
    } else {
      this.subscribeToSaveResponse(this.zoneService.create(zone));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IZone>>): void {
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

  protected updateForm(zone: IZone): void {
    this.zone = zone;
    this.zoneFormService.resetForm(this.editForm, zone);

    this.coordonneesCollection = this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(
      this.coordonneesCollection,
      zone.coordonnees,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.coordonneesService
      .query({ filter: 'zone-is-null' })
      .pipe(map((res: HttpResponse<ICoordonnees[]>) => res.body ?? []))
      .pipe(
        map((coordonnees: ICoordonnees[]) =>
          this.coordonneesService.addCoordonneesToCollectionIfMissing<ICoordonnees>(coordonnees, this.zone?.coordonnees),
        ),
      )
      .subscribe((coordonnees: ICoordonnees[]) => (this.coordonneesCollection = coordonnees));
  }
}
