import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import CoordonneesResolve from './route/coordonnees-routing-resolve.service';

const coordonneesRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/coordonnees.component').then(m => m.CoordonneesComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/coordonnees-detail.component').then(m => m.CoordonneesDetailComponent),
    resolve: {
      coordonnees: CoordonneesResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/coordonnees-update.component').then(m => m.CoordonneesUpdateComponent),
    resolve: {
      coordonnees: CoordonneesResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/coordonnees-update.component').then(m => m.CoordonneesUpdateComponent),
    resolve: {
      coordonnees: CoordonneesResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default coordonneesRoute;
