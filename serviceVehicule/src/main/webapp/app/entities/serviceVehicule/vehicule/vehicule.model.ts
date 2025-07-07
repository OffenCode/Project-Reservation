import { ICoordonnees } from 'app/entities/serviceVehicule/coordonnees/coordonnees.model';
import { Status } from 'app/entities/enumerations/status.model';
import { EtatVehicule } from 'app/entities/enumerations/etat-vehicule.model';

export interface IVehicule {
  id: number;
  matricule?: string | null;
  marque?: string | null;
  annee?: number | null;
  proprietaireId?: number | null;
  status?: keyof typeof Status | null;
  etat?: keyof typeof EtatVehicule | null;
  aGps?: boolean | null;
  coordonneeActuelle?: Pick<ICoordonnees, 'id'> | null;
}

export type NewVehicule = Omit<IVehicule, 'id'> & { id: null };
