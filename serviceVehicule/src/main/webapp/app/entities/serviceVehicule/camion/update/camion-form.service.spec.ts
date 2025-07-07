import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../camion.test-samples';

import { CamionFormService } from './camion-form.service';

describe('Camion Form Service', () => {
  let service: CamionFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CamionFormService);
  });

  describe('Service methods', () => {
    describe('createCamionFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCamionFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nbEssieux: expect.any(Object),
            longueur: expect.any(Object),
            hauteur: expect.any(Object),
            type: expect.any(Object),
            vehicule: expect.any(Object),
          }),
        );
      });

      it('passing ICamion should create a new form with FormGroup', () => {
        const formGroup = service.createCamionFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            nbEssieux: expect.any(Object),
            longueur: expect.any(Object),
            hauteur: expect.any(Object),
            type: expect.any(Object),
            vehicule: expect.any(Object),
          }),
        );
      });
    });

    describe('getCamion', () => {
      it('should return NewCamion for default Camion initial value', () => {
        const formGroup = service.createCamionFormGroup(sampleWithNewData);

        const camion = service.getCamion(formGroup) as any;

        expect(camion).toMatchObject(sampleWithNewData);
      });

      it('should return NewCamion for empty Camion initial value', () => {
        const formGroup = service.createCamionFormGroup();

        const camion = service.getCamion(formGroup) as any;

        expect(camion).toMatchObject({});
      });

      it('should return ICamion', () => {
        const formGroup = service.createCamionFormGroup(sampleWithRequiredData);

        const camion = service.getCamion(formGroup) as any;

        expect(camion).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICamion should not enable id FormControl', () => {
        const formGroup = service.createCamionFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCamion should disable id FormControl', () => {
        const formGroup = service.createCamionFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
