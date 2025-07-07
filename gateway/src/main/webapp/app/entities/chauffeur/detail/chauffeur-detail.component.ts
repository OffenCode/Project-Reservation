import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatePipe } from 'app/shared/date';
import { IChauffeur } from '../chauffeur.model';

@Component({
  selector: 'sc-chauffeur-detail',
  templateUrl: './chauffeur-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatePipe],
})
export class ChauffeurDetailComponent {
  chauffeur = input<IChauffeur | null>(null);

  previousState(): void {
    window.history.back();
  }
}
