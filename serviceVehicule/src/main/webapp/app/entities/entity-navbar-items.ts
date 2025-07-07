import NavbarItem from 'app/layouts/navbar/navbar-item.model';

export const EntityNavbarItems: NavbarItem[] = [
  {
    name: 'Vehicule',
    route: '/servicevehicule/vehicule',
    translationKey: 'global.menu.entities.serviceVehiculeVehicule',
  },
  {
    name: 'Camion',
    route: '/servicevehicule/camion',
    translationKey: 'global.menu.entities.serviceVehiculeCamion',
  },
  {
    name: 'Coordonnees',
    route: '/servicevehicule/coordonnees',
    translationKey: 'global.menu.entities.serviceVehiculeCoordonnees',
  },
];
