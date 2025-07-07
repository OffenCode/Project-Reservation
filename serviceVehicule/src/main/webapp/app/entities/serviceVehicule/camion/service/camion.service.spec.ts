import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { ICamion } from '../camion.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../camion.test-samples';

import { CamionService } from './camion.service';

const requireRestSample: ICamion = {
  ...sampleWithRequiredData,
};

describe('Camion Service', () => {
  let service: CamionService;
  let httpMock: HttpTestingController;
  let expectedResult: ICamion | ICamion[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(CamionService);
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

    it('should create a Camion', () => {
      const camion = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(camion).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Camion', () => {
      const camion = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(camion).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Camion', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Camion', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Camion', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCamionToCollectionIfMissing', () => {
      it('should add a Camion to an empty array', () => {
        const camion: ICamion = sampleWithRequiredData;
        expectedResult = service.addCamionToCollectionIfMissing([], camion);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(camion);
      });

      it('should not add a Camion to an array that contains it', () => {
        const camion: ICamion = sampleWithRequiredData;
        const camionCollection: ICamion[] = [
          {
            ...camion,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCamionToCollectionIfMissing(camionCollection, camion);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Camion to an array that doesn't contain it", () => {
        const camion: ICamion = sampleWithRequiredData;
        const camionCollection: ICamion[] = [sampleWithPartialData];
        expectedResult = service.addCamionToCollectionIfMissing(camionCollection, camion);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(camion);
      });

      it('should add only unique Camion to an array', () => {
        const camionArray: ICamion[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const camionCollection: ICamion[] = [sampleWithRequiredData];
        expectedResult = service.addCamionToCollectionIfMissing(camionCollection, ...camionArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const camion: ICamion = sampleWithRequiredData;
        const camion2: ICamion = sampleWithPartialData;
        expectedResult = service.addCamionToCollectionIfMissing([], camion, camion2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(camion);
        expect(expectedResult).toContain(camion2);
      });

      it('should accept null and undefined values', () => {
        const camion: ICamion = sampleWithRequiredData;
        expectedResult = service.addCamionToCollectionIfMissing([], null, camion, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(camion);
      });

      it('should return initial array if no Camion is added', () => {
        const camionCollection: ICamion[] = [sampleWithRequiredData];
        expectedResult = service.addCamionToCollectionIfMissing(camionCollection, undefined, null);
        expect(expectedResult).toEqual(camionCollection);
      });
    });

    describe('compareCamion', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCamion(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 5968 };
        const entity2 = null;

        const compareResult1 = service.compareCamion(entity1, entity2);
        const compareResult2 = service.compareCamion(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 5968 };
        const entity2 = { id: 14854 };

        const compareResult1 = service.compareCamion(entity1, entity2);
        const compareResult2 = service.compareCamion(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 5968 };
        const entity2 = { id: 5968 };

        const compareResult1 = service.compareCamion(entity1, entity2);
        const compareResult2 = service.compareCamion(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
