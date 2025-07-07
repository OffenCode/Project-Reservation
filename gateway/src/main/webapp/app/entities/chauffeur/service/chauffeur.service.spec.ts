import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IChauffeur } from '../chauffeur.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../chauffeur.test-samples';

import { ChauffeurService, RestChauffeur } from './chauffeur.service';

const requireRestSample: RestChauffeur = {
  ...sampleWithRequiredData,
  dateNaissance: sampleWithRequiredData.dateNaissance?.format(DATE_FORMAT),
};

describe('Chauffeur Service', () => {
  let service: ChauffeurService;
  let httpMock: HttpTestingController;
  let expectedResult: IChauffeur | IChauffeur[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ChauffeurService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a Chauffeur', () => {
      const chauffeur = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(chauffeur).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Chauffeur', () => {
      const chauffeur = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(chauffeur).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Chauffeur', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Chauffeur', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Chauffeur', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addChauffeurToCollectionIfMissing', () => {
      it('should add a Chauffeur to an empty array', () => {
        const chauffeur: IChauffeur = sampleWithRequiredData;
        expectedResult = service.addChauffeurToCollectionIfMissing([], chauffeur);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(chauffeur);
      });

      it('should not add a Chauffeur to an array that contains it', () => {
        const chauffeur: IChauffeur = sampleWithRequiredData;
        const chauffeurCollection: IChauffeur[] = [
          {
            ...chauffeur,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addChauffeurToCollectionIfMissing(chauffeurCollection, chauffeur);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Chauffeur to an array that doesn't contain it", () => {
        const chauffeur: IChauffeur = sampleWithRequiredData;
        const chauffeurCollection: IChauffeur[] = [sampleWithPartialData];
        expectedResult = service.addChauffeurToCollectionIfMissing(chauffeurCollection, chauffeur);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(chauffeur);
      });

      it('should add only unique Chauffeur to an array', () => {
        const chauffeurArray: IChauffeur[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const chauffeurCollection: IChauffeur[] = [sampleWithRequiredData];
        expectedResult = service.addChauffeurToCollectionIfMissing(chauffeurCollection, ...chauffeurArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const chauffeur: IChauffeur = sampleWithRequiredData;
        const chauffeur2: IChauffeur = sampleWithPartialData;
        expectedResult = service.addChauffeurToCollectionIfMissing([], chauffeur, chauffeur2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(chauffeur);
        expect(expectedResult).toContain(chauffeur2);
      });

      it('should accept null and undefined values', () => {
        const chauffeur: IChauffeur = sampleWithRequiredData;
        expectedResult = service.addChauffeurToCollectionIfMissing([], null, chauffeur, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(chauffeur);
      });

      it('should return initial array if no Chauffeur is added', () => {
        const chauffeurCollection: IChauffeur[] = [sampleWithRequiredData];
        expectedResult = service.addChauffeurToCollectionIfMissing(chauffeurCollection, undefined, null);
        expect(expectedResult).toEqual(chauffeurCollection);
      });
    });

    describe('compareChauffeur', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareChauffeur(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 32098 };
        const entity2 = null;

        const compareResult1 = service.compareChauffeur(entity1, entity2);
        const compareResult2 = service.compareChauffeur(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 32098 };
        const entity2 = { id: 8705 };

        const compareResult1 = service.compareChauffeur(entity1, entity2);
        const compareResult2 = service.compareChauffeur(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 32098 };
        const entity2 = { id: 32098 };

        const compareResult1 = service.compareChauffeur(entity1, entity2);
        const compareResult2 = service.compareChauffeur(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
