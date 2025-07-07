import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IVehicule } from 'app/entities/serviceVehicule/vehicule/vehicule.model';
import { VehiculeService } from 'app/entities/serviceVehicule/vehicule/service/vehicule.service';
import { CamionService } from '../service/camion.service';
import { ICamion } from '../camion.model';
import { CamionFormService } from './camion-form.service';

import { CamionUpdateComponent } from './camion-update.component';

describe('Camion Management Update Component', () => {
  let comp: CamionUpdateComponent;
  let fixture: ComponentFixture<CamionUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let camionFormService: CamionFormService;
  let camionService: CamionService;
  let vehiculeService: VehiculeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [CamionUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(CamionUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CamionUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    camionFormService = TestBed.inject(CamionFormService);
    camionService = TestBed.inject(CamionService);
    vehiculeService = TestBed.inject(VehiculeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call vehicule query and add missing value', () => {
      const camion: ICamion = { id: 14854 };
      const vehicule: IVehicule = { id: 32197 };
      camion.vehicule = vehicule;

      const vehiculeCollection: IVehicule[] = [{ id: 32197 }];
      jest.spyOn(vehiculeService, 'query').mockReturnValue(of(new HttpResponse({ body: vehiculeCollection })));
      const expectedCollection: IVehicule[] = [vehicule, ...vehiculeCollection];
      jest.spyOn(vehiculeService, 'addVehiculeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ camion });
      comp.ngOnInit();

      expect(vehiculeService.query).toHaveBeenCalled();
      expect(vehiculeService.addVehiculeToCollectionIfMissing).toHaveBeenCalledWith(vehiculeCollection, vehicule);
      expect(comp.vehiculesCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const camion: ICamion = { id: 14854 };
      const vehicule: IVehicule = { id: 32197 };
      camion.vehicule = vehicule;

      activatedRoute.data = of({ camion });
      comp.ngOnInit();

      expect(comp.vehiculesCollection).toContainEqual(vehicule);
      expect(comp.camion).toEqual(camion);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICamion>>();
      const camion = { id: 5968 };
      jest.spyOn(camionFormService, 'getCamion').mockReturnValue(camion);
      jest.spyOn(camionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ camion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: camion }));
      saveSubject.complete();

      // THEN
      expect(camionFormService.getCamion).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(camionService.update).toHaveBeenCalledWith(expect.objectContaining(camion));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICamion>>();
      const camion = { id: 5968 };
      jest.spyOn(camionFormService, 'getCamion').mockReturnValue({ id: null });
      jest.spyOn(camionService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ camion: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: camion }));
      saveSubject.complete();

      // THEN
      expect(camionFormService.getCamion).toHaveBeenCalled();
      expect(camionService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICamion>>();
      const camion = { id: 5968 };
      jest.spyOn(camionService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ camion });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(camionService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareVehicule', () => {
      it('should forward to vehiculeService', () => {
        const entity = { id: 32197 };
        const entity2 = { id: 5417 };
        jest.spyOn(vehiculeService, 'compareVehicule');
        comp.compareVehicule(entity, entity2);
        expect(vehiculeService.compareVehicule).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
