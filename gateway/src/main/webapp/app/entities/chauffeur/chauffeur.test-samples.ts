import dayjs from 'dayjs/esm';

import { IChauffeur, NewChauffeur } from './chauffeur.model';

export const sampleWithRequiredData: IChauffeur = {
  id: 10802,
  numeroPermis: 'certainly athwart',
};

export const sampleWithPartialData: IChauffeur = {
  id: 23736,
  numeroPermis: 'synergy utilized barring',
};

export const sampleWithFullData: IChauffeur = {
  id: 17716,
  numeroPermis: 'nervous',
  adresse: 'anenst',
  telephone: '673-933-1963 x21444',
  dateNaissance: dayjs('2025-07-06'),
};

export const sampleWithNewData: NewChauffeur = {
  numeroPermis: 'dally serve',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
