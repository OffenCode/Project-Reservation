import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ICamion } from '../camion.model';
import { CamionService } from '../service/camion.service';

@Component({
  templateUrl: './camion-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class CamionDeleteDialogComponent {
  camion?: ICamion;

  protected camionService = inject(CamionService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.camionService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
