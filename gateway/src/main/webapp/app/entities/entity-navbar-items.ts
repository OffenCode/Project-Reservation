import NavbarItem from 'app/layouts/navbar/navbar-item.model';

export const EntityNavbarItems: NavbarItem[] = [
  {
    name: 'Client',
    route: '/client',
    translationKey: 'global.menu.entities.client',
  },
  {
    name: 'Admin',
    route: '/admin',
    translationKey: 'global.menu.entities.admin',
  },
  {
    name: 'Proprietaire',
    route: '/proprietaire',
    translationKey: 'global.menu.entities.proprietaire',
  },
  {
    name: 'Chauffeur',
    route: '/chauffeur',
    translationKey: 'global.menu.entities.chauffeur',
  },
  {
    name: 'Coordonnees',
    route: '/coordonnees',
    translationKey: 'global.menu.entities.coordonnees',
  },
];
