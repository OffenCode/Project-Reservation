import dayjs from 'dayjs/esm';
import { IZone } from 'app/entities/serviceReservation/zone/zone.model';
import { StatusReservation } from 'app/entities/enumerations/status-reservation.model';

export interface IReservation {
  id: number;
  prix?: number | null;
  status?: keyof typeof StatusReservation | null;
  dateDepat?: dayjs.Dayjs | null;
  dateArrivee?: dayjs.Dayjs | null;
  heureDepart?: number | null;
  heureArrivee?: number | null;
  produitId?: number | null;
  vehiculeId?: number | null;
  zone?: Pick<IZone, 'id'> | null;
}

export type NewReservation = Omit<IReservation, 'id'> & { id: null };
