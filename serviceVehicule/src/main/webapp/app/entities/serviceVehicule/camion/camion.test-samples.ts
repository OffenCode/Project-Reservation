import { ICamion, NewCamion } from './camion.model';

export const sampleWithRequiredData: ICamion = {
  id: 2818,
};

export const sampleWithPartialData: ICamion = {
  id: 22174,
  hauteur: 24109,
  type: 'FRIGROFIQUE',
};

export const sampleWithFullData: ICamion = {
  id: 7344,
  nbEssieux: 22192,
  longueur: 4684,
  hauteur: 10545,
  type: 'FRIGROFIQUE',
};

export const sampleWithNewData: NewCamion = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
