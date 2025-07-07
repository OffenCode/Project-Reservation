import { IVehicule, NewVehicule } from './vehicule.model';

export const sampleWithRequiredData: IVehicule = {
  id: 24059,
  matricule: 'coaxingly overload',
};

export const sampleWithPartialData: IVehicule = {
  id: 6412,
  matricule: 'whisper fleck oxidize',
  etat: 'EN_PANE',
};

export const sampleWithFullData: IVehicule = {
  id: 1566,
  matricule: 'mothball yowza sticker',
  marque: 'kindly nerve suddenly',
  annee: 24365,
  proprietaireId: 27961,
  status: 'NON_AFFECTE',
  etat: 'MAINTENANCE',
  aGps: true,
};

export const sampleWithNewData: NewVehicule = {
  matricule: 'exploration',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
