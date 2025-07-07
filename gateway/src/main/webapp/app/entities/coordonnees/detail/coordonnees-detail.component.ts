import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { ICoordonnees } from '../coordonnees.model';

@Component({
  selector: 'sc-coordonnees-detail',
  templateUrl: './coordonnees-detail.component.html',
  imports: [SharedModule, RouterModule, FormatMediumDatetimePipe],
})
export class CoordonneesDetailComponent {
  coordonnees = input<ICoordonnees | null>(null);

  previousState(): void {
    window.history.back();
  }
}
