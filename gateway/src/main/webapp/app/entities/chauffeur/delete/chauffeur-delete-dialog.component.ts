import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IChauffeur } from '../chauffeur.model';
import { ChauffeurService } from '../service/chauffeur.service';

@Component({
  templateUrl: './chauffeur-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class ChauffeurDeleteDialogComponent {
  chauffeur?: IChauffeur;

  protected chauffeurService = inject(ChauffeurService);
  protected activeModal = inject(NgbActiveModal);

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.chauffeurService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
