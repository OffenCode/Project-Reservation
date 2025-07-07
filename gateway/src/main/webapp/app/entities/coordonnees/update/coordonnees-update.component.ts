import { Component, OnInit, inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICoordonnees } from '../coordonnees.model';
import { CoordonneesService } from '../service/coordonnees.service';
import { CoordonneesFormGroup, CoordonneesFormService } from './coordonnees-form.service';

@Component({
  selector: 'sc-coordonnees-update',
  templateUrl: './coordonnees-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CoordonneesUpdateComponent implements OnInit {
  isSaving = false;
  coordonnees: ICoordonnees | null = null;

  protected coordonneesService = inject(CoordonneesService);
  protected coordonneesFormService = inject(CoordonneesFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: CoordonneesFormGroup = this.coordonneesFormService.createCoordonneesFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ coordonnees }) => {
      this.coordonnees = coordonnees;
      if (coordonnees) {
        this.updateForm(coordonnees);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const coordonnees = this.coordonneesFormService.getCoordonnees(this.editForm);
    if (coordonnees.id !== null) {
      this.subscribeToSaveResponse(this.coordonneesService.update(coordonnees));
    } else {
      this.subscribeToSaveResponse(this.coordonneesService.create(coordonnees));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICoordonnees>>): void {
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

  protected updateForm(coordonnees: ICoordonnees): void {
    this.coordonnees = coordonnees;
    this.coordonneesFormService.resetForm(this.editForm, coordonnees);
  }
}
