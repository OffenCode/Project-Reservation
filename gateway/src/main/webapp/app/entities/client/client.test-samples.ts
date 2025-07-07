import { IClient, NewClient } from './client.model';

export const sampleWithRequiredData: IClient = {
  id: 16289,
  ninea: 'save colour yippee',
};

export const sampleWithPartialData: IClient = {
  id: 8997,
  ninea: 'ah',
  registreCommerce: 127,
  adresse: 'truly harvest',
  telephone: '(257) 774-1245 x833',
};

export const sampleWithFullData: IClient = {
  id: 31496,
  ninea: 'boohoo shipper soggy',
  registreCommerce: 16544,
  adresse: 'ack a beret',
  telephone: '(695) 886-8824 x6070',
};

export const sampleWithNewData: NewClient = {
  ninea: 'seemingly excepting',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
