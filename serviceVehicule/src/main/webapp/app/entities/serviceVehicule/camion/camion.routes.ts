import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import CamionResolve from './route/camion-routing-resolve.service';

const camionRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/camion.component').then(m => m.CamionComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/camion-detail.component').then(m => m.CamionDetailComponent),
    resolve: {
      camion: CamionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/camion-update.component').then(m => m.CamionUpdateComponent),
    resolve: {
      camion: CamionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/camion-update.component').then(m => m.CamionUpdateComponent),
    resolve: {
      camion: CamionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default camionRoute;
