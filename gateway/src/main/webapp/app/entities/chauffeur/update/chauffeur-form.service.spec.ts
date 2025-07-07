import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../chauffeur.test-samples';

import { ChauffeurFormService } from './chauffeur-form.service';

describe('Chauffeur Form Service', () => {
  let service: ChauffeurFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ChauffeurFormService);
  });

  describe('Service methods', () => {
    describe('createChauffeurFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createChauffeurFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            numeroPermis: expect.any(Object),
            adresse: expect.any(Object),
            telephone: expect.any(Object),
            dateNaissance: expect.any(Object),
            user: expect.any(Object),
            proprietaire: expect.any(Object),
          }),
        );
      });

      it('passing IChauffeur should create a new form with FormGroup', () => {
        const formGroup = service.createChauffeurFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            numeroPermis: expect.any(Object),
            adresse: expect.any(Object),
            telephone: expect.any(Object),
            dateNaissance: expect.any(Object),
            user: expect.any(Object),
            proprietaire: expect.any(Object),
          }),
        );
      });
    });

    describe('getChauffeur', () => {
      it('should return NewChauffeur for default Chauffeur initial value', () => {
        const formGroup = service.createChauffeurFormGroup(sampleWithNewData);

        const chauffeur = service.getChauffeur(formGroup) as any;

        expect(chauffeur).toMatchObject(sampleWithNewData);
      });

      it('should return NewChauffeur for empty Chauffeur initial value', () => {
        const formGroup = service.createChauffeurFormGroup();

        const chauffeur = service.getChauffeur(formGroup) as any;

        expect(chauffeur).toMatchObject({});
      });

      it('should return IChauffeur', () => {
        const formGroup = service.createChauffeurFormGroup(sampleWithRequiredData);

        const chauffeur = service.getChauffeur(formGroup) as any;

        expect(chauffeur).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IChauffeur should not enable id FormControl', () => {
        const formGroup = service.createChauffeurFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewChauffeur should disable id FormControl', () => {
        const formGroup = service.createChauffeurFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
