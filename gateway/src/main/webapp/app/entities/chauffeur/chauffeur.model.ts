import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IProprietaire } from 'app/entities/proprietaire/proprietaire.model';

export interface IChauffeur {
  id: number;
  numeroPermis?: string | null;
  adresse?: string | null;
  telephone?: string | null;
  dateNaissance?: dayjs.Dayjs | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
  proprietaire?: Pick<IProprietaire, 'id'> | null;
}

export type NewChauffeur = Omit<IChauffeur, 'id'> & { id: null };
