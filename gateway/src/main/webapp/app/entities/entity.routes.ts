import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'gatewayApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'client',
    data: { pageTitle: 'gatewayApp.client.home.title' },
    loadChildren: () => import('./client/client.routes'),
  },
  {
    path: 'admin',
    data: { pageTitle: 'gatewayApp.admin.home.title' },
    loadChildren: () => import('./admin/admin.routes'),
  },
  {
    path: 'proprietaire',
    data: { pageTitle: 'gatewayApp.proprietaire.home.title' },
    loadChildren: () => import('./proprietaire/proprietaire.routes'),
  },
  {
    path: 'chauffeur',
    data: { pageTitle: 'gatewayApp.chauffeur.home.title' },
    loadChildren: () => import('./chauffeur/chauffeur.routes'),
  },
  {
    path: 'coordonnees',
    data: { pageTitle: 'gatewayApp.coordonnees.home.title' },
    loadChildren: () => import('./coordonnees/coordonnees.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
