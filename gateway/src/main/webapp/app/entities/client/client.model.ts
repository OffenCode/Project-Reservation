import { IUser } from 'app/entities/user/user.model';
import { ICoordonnees } from 'app/entities/coordonnees/coordonnees.model';
import { IAdmin } from 'app/entities/admin/admin.model';

export interface IClient {
  id: number;
  ninea?: string | null;
  registreCommerce?: number | null;
  adresse?: string | null;
  telephone?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  coordonneeActuelle?: Pick<ICoordonnees, 'id'> | null;
  admin?: Pick<IAdmin, 'id'> | null;
}

export type NewClient = Omit<IClient, 'id'> & { id: null };
