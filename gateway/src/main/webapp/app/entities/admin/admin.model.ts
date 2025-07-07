import { IUser } from 'app/entities/user/user.model';

export interface IAdmin {
  id: number;
  organisation?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewAdmin = Omit<IAdmin, 'id'> & { id: null };
