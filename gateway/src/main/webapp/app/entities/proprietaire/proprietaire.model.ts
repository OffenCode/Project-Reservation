import { IUser } from 'app/entities/user/user.model';
import { IAdmin } from 'app/entities/admin/admin.model';

export interface IProprietaire {
  id: number;
  ninea?: string | null;
  adresse?: string | null;
  telephone?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  admin?: Pick<IAdmin, 'id'> | null;
}

export type NewProprietaire = Omit<IProprietaire, 'id'> & { id: null };
