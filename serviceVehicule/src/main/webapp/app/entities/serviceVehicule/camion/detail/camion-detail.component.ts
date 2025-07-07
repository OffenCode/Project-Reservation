import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { ICamion } from '../camion.model';

@Component({
  selector: 'sc-camion-detail',
  templateUrl: './camion-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class CamionDetailComponent {
  camion = input<ICamion | null>(null);

  previousState(): void {
    window.history.back();
  }
}
