import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ICoordonnees } from '../coordonnees.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../coordonnees.test-samples';

import { CoordonneesService, RestCoordonnees } from './coordonnees.service';

const requireRestSample: RestCoordonnees = {
  ...sampleWithRequiredData,
  timestamp: sampleWithRequiredData.timestamp?.toJSON(),
};

describe('Coordonnees Service', () => {
  let service: CoordonneesService;
  let httpMock: HttpTestingController;
  let expectedResult: ICoordonnees | ICoordonnees[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(CoordonneesService);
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

    it('should create a Coordonnees', () => {
      const coordonnees = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(coordonnees).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Coordonnees', () => {
      const coordonnees = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(coordonnees).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Coordonnees', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Coordonnees', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Coordonnees', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCoordonneesToCollectionIfMissing', () => {
      it('should add a Coordonnees to an empty array', () => {
        const coordonnees: ICoordonnees = sampleWithRequiredData;
        expectedResult = service.addCoordonneesToCollectionIfMissing([], coordonnees);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(coordonnees);
      });

      it('should not add a Coordonnees to an array that contains it', () => {
        const coordonnees: ICoordonnees = sampleWithRequiredData;
        const coordonneesCollection: ICoordonnees[] = [
          {
            ...coordonnees,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCoordonneesToCollectionIfMissing(coordonneesCollection, coordonnees);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Coordonnees to an array that doesn't contain it", () => {
        const coordonnees: ICoordonnees = sampleWithRequiredData;
        const coordonneesCollection: ICoordonnees[] = [sampleWithPartialData];
        expectedResult = service.addCoordonneesToCollectionIfMissing(coordonneesCollection, coordonnees);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(coordonnees);
      });

      it('should add only unique Coordonnees to an array', () => {
        const coordonneesArray: ICoordonnees[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const coordonneesCollection: ICoordonnees[] = [sampleWithRequiredData];
        expectedResult = service.addCoordonneesToCollectionIfMissing(coordonneesCollection, ...coordonneesArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const coordonnees: ICoordonnees = sampleWithRequiredData;
        const coordonnees2: ICoordonnees = sampleWithPartialData;
        expectedResult = service.addCoordonneesToCollectionIfMissing([], coordonnees, coordonnees2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(coordonnees);
        expect(expectedResult).toContain(coordonnees2);
      });

      it('should accept null and undefined values', () => {
        const coordonnees: ICoordonnees = sampleWithRequiredData;
        expectedResult = service.addCoordonneesToCollectionIfMissing([], null, coordonnees, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(coordonnees);
      });

      it('should return initial array if no Coordonnees is added', () => {
        const coordonneesCollection: ICoordonnees[] = [sampleWithRequiredData];
        expectedResult = service.addCoordonneesToCollectionIfMissing(coordonneesCollection, undefined, null);
        expect(expectedResult).toEqual(coordonneesCollection);
      });
    });

    describe('compareCoordonnees', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCoordonnees(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 26916 };
        const entity2 = null;

        const compareResult1 = service.compareCoordonnees(entity1, entity2);
        const compareResult2 = service.compareCoordonnees(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 26916 };
        const entity2 = { id: 13712 };

        const compareResult1 = service.compareCoordonnees(entity1, entity2);
        const compareResult2 = service.compareCoordonnees(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 26916 };
        const entity2 = { id: 26916 };

        const compareResult1 = service.compareCoordonnees(entity1, entity2);
        const compareResult2 = service.compareCoordonnees(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
