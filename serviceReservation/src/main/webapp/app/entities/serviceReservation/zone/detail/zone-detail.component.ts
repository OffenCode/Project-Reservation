import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IZone } from '../zone.model';

@Component({
  selector: 'sc-zone-detail',
  templateUrl: './zone-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class ZoneDetailComponent {
  zone = input<IZone | null>(null);

  previousState(): void {
    window.history.back();
  }
}
