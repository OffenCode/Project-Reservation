import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import ChauffeurResolve from './route/chauffeur-routing-resolve.service';

const chauffeurRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/chauffeur.component').then(m => m.ChauffeurComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/chauffeur-detail.component').then(m => m.ChauffeurDetailComponent),
    resolve: {
      chauffeur: ChauffeurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/chauffeur-update.component').then(m => m.ChauffeurUpdateComponent),
    resolve: {
      chauffeur: ChauffeurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/chauffeur-update.component').then(m => m.ChauffeurUpdateComponent),
    resolve: {
      chauffeur: ChauffeurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default chauffeurRoute;
