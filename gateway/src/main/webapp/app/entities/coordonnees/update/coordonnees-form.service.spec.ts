import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../coordonnees.test-samples';

import { CoordonneesFormService } from './coordonnees-form.service';

describe('Coordonnees Form Service', () => {
  let service: CoordonneesFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CoordonneesFormService);
  });

  describe('Service methods', () => {
    describe('createCoordonneesFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCoordonneesFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            timestamp: expect.any(Object),
          }),
        );
      });

      it('passing ICoordonnees should create a new form with FormGroup', () => {
        const formGroup = service.createCoordonneesFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            timestamp: expect.any(Object),
          }),
        );
      });
    });

    describe('getCoordonnees', () => {
      it('should return NewCoordonnees for default Coordonnees initial value', () => {
        const formGroup = service.createCoordonneesFormGroup(sampleWithNewData);

        const coordonnees = service.getCoordonnees(formGroup) as any;

        expect(coordonnees).toMatchObject(sampleWithNewData);
      });

      it('should return NewCoordonnees for empty Coordonnees initial value', () => {
        const formGroup = service.createCoordonneesFormGroup();

        const coordonnees = service.getCoordonnees(formGroup) as any;

        expect(coordonnees).toMatchObject({});
      });

      it('should return ICoordonnees', () => {
        const formGroup = service.createCoordonneesFormGroup(sampleWithRequiredData);

        const coordonnees = service.getCoordonnees(formGroup) as any;

        expect(coordonnees).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICoordonnees should not enable id FormControl', () => {
        const formGroup = service.createCoordonneesFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCoordonnees should disable id FormControl', () => {
        const formGroup = service.createCoordonneesFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
