import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'reservation',
    data: { pageTitle: 'serviceReservationApp.serviceReservationReservation.home.title' },
    loadChildren: () => import('./serviceReservation/reservation/reservation.routes'),
  },
  {
    path: 'zone',
    data: { pageTitle: 'serviceReservationApp.serviceReservationZone.home.title' },
    loadChildren: () => import('./serviceReservation/zone/zone.routes'),
  },
  {
    path: 'coordonnees',
    data: { pageTitle: 'serviceReservationApp.serviceReservationCoordonnees.home.title' },
    loadChildren: () => import('./serviceReservation/coordonnees/coordonnees.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
