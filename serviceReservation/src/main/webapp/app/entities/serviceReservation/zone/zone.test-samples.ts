import { IZone, NewZone } from './zone.model';

export const sampleWithRequiredData: IZone = {
  id: 32565,
};

export const sampleWithPartialData: IZone = {
  id: 28484,
};

export const sampleWithFullData: IZone = {
  id: 20774,
  nom: 'after gleefully decryption',
  description: 'for',
};

export const sampleWithNewData: NewZone = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
