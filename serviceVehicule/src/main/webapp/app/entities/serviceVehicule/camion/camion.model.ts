import { IVehicule } from 'app/entities/serviceVehicule/vehicule/vehicule.model';
import { TypeCamion } from 'app/entities/enumerations/type-camion.model';

export interface ICamion {
  id: number;
  nbEssieux?: number | null;
  longueur?: number | null;
  hauteur?: number | null;
  type?: keyof typeof TypeCamion | null;
  vehicule?: Pick<IVehicule, 'id'> | null;
}

export type NewCamion = Omit<ICamion, 'id'> & { id: null };
