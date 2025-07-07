import { IProprietaire, NewProprietaire } from './proprietaire.model';

export const sampleWithRequiredData: IProprietaire = {
  id: 22087,
  ninea: 'past tightly',
};

export const sampleWithPartialData: IProprietaire = {
  id: 30542,
  ninea: 'with lest redraw',
  adresse: 'babushka scent',
};

export const sampleWithFullData: IProprietaire = {
  id: 9125,
  ninea: 'psst',
  adresse: 'lighthearted',
  telephone: '(327) 353-3748 x3590',
};

export const sampleWithNewData: NewProprietaire = {
  ninea: 'honestly whose',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
