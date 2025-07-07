import dayjs from 'dayjs/esm';

import { IReservation, NewReservation } from './reservation.model';

export const sampleWithRequiredData: IReservation = {
  id: 30105,
  prix: 19244.45,
};

export const sampleWithPartialData: IReservation = {
  id: 9932,
  prix: 2300.18,
  status: 'EN_COURS',
  dateArrivee: dayjs('2025-07-06'),
  heureDepart: 5108,
  produitId: 15348,
  vehiculeId: 20269,
};

export const sampleWithFullData: IReservation = {
  id: 27073,
  prix: 8998.43,
  status: 'EN_COURS',
  dateDepat: dayjs('2025-07-06'),
  dateArrivee: dayjs('2025-07-07'),
  heureDepart: 23114,
  heureArrivee: 18279,
  produitId: 26098,
  vehiculeId: 22671,
};

export const sampleWithNewData: NewReservation = {
  prix: 11010.73,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
