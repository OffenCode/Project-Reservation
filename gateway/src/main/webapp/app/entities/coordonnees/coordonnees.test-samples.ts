import dayjs from 'dayjs/esm';

import { ICoordonnees, NewCoordonnees } from './coordonnees.model';

export const sampleWithRequiredData: ICoordonnees = {
  id: 32122,
};

export const sampleWithPartialData: ICoordonnees = {
  id: 10932,
  longitude: 11289.29,
};

export const sampleWithFullData: ICoordonnees = {
  id: 14557,
  latitude: 17471.83,
  longitude: 178.97,
  timestamp: dayjs('2025-07-06T13:24'),
};

export const sampleWithNewData: NewCoordonnees = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
