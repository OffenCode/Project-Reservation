import { ICoordonnees } from 'app/entities/serviceReservation/coordonnees/coordonnees.model';

export interface IZone {
  id: number;
  nom?: string | null;
  description?: string | null;
  coordonnees?: Pick<ICoordonnees, 'id'> | null;
}

export type NewZone = Omit<IZone, 'id'> & { id: null };
