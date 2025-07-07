import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'vehicule',
    data: { pageTitle: 'serviceVehiculeApp.serviceVehiculeVehicule.home.title' },
    loadChildren: () => import('./serviceVehicule/vehicule/vehicule.routes'),
  },
  {
    path: 'camion',
    data: { pageTitle: 'serviceVehiculeApp.serviceVehiculeCamion.home.title' },
    loadChildren: () => import('./serviceVehicule/camion/camion.routes'),
  },
  {
    path: 'coordonnees',
    data: { pageTitle: 'serviceVehiculeApp.serviceVehiculeCoordonnees.home.title' },
    loadChildren: () => import('./serviceVehicule/coordonnees/coordonnees.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
