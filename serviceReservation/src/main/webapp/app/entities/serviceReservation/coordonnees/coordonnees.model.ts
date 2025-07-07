import dayjs from 'dayjs/esm';

export interface ICoordonnees {
  id: number;
  latitude?: number | null;
  longitude?: number | null;
  timestamp?: dayjs.Dayjs | null;
}

export type NewCoordonnees = Omit<ICoordonnees, 'id'> & { id: null };
