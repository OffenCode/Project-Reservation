import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ICoordonnees } from '../coordonnees.model';
import { CoordonneesService } from '../service/coordonnees.service';

@Component({
  templateUrl: './coordonnees-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class CoordonneesDeleteDialogComponent {
  coordonnees?: ICoordonnees;

  protected coordonneesService = inject(CoordonneesService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.coordonneesService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
