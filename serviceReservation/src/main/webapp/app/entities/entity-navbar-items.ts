import NavbarItem from 'app/layouts/navbar/navbar-item.model';

export const EntityNavbarItems: NavbarItem[] = [
  {
    name: 'Reservation',
    route: '/servicereservation/reservation',
    translationKey: 'global.menu.entities.serviceReservationReservation',
  },
  {
    name: 'Zone',
    route: '/servicereservation/zone',
    translationKey: 'global.menu.entities.serviceReservationZone',
  },
  {
    name: 'Coordonnees',
    route: '/servicereservation/coordonnees',
    translationKey: 'global.menu.entities.serviceReservationCoordonnees',
  },
];
