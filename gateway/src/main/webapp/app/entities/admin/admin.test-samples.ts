import { IAdmin, NewAdmin } from './admin.model';

export const sampleWithRequiredData: IAdmin = {
  id: 12297,
};

export const sampleWithPartialData: IAdmin = {
  id: 18825,
  organisation: 'white',
};

export const sampleWithFullData: IAdmin = {
  id: 23061,
  organisation: 'adventurously',
};

export const sampleWithNewData: NewAdmin = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
