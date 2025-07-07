import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { ICoordonnees } from 'app/entities/serviceVehicule/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/serviceVehicule/coordonnees/service/coordonnees.service';
import { VehiculeService } from '../service/vehicule.service';
import { IVehicule } from '../vehicule.model';
import { VehiculeFormService } from './vehicule-form.service';

import { VehiculeUpdateComponent } from './vehicule-update.component';

describe('Vehicule Management Update Component', () => {
  let comp: VehiculeUpdateComponent;
  let fixture: ComponentFixture<VehiculeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let vehiculeFormService: VehiculeFormService;
  let vehiculeService: VehiculeService;
  let coordonneesService: CoordonneesService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [VehiculeUpdateComponent],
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
      .overrideTemplate(VehiculeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(VehiculeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    vehiculeFormService = TestBed.inject(VehiculeFormService);
    vehiculeService = TestBed.inject(VehiculeService);
    coordonneesService = TestBed.inject(CoordonneesService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call coordonneeActuelle query and add missing value', () => {
      const vehicule: IVehicule = { id: 5417 };
      const coordonneeActuelle: ICoordonnees = { id: 26916 };
      vehicule.coordonneeActuelle = coordonneeActuelle;

      const coordonneeActuelleCollection: ICoordonnees[] = [{ id: 26916 }];
      jest.spyOn(coordonneesService, 'query').mockReturnValue(of(new HttpResponse({ body: coordonneeActuelleCollection })));
      const expectedCollection: ICoordonnees[] = [coordonneeActuelle, ...coordonneeActuelleCollection];
      jest.spyOn(coordonneesService, 'addCoordonneesToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ vehicule });
      comp.ngOnInit();

      expect(coordonneesService.query).toHaveBeenCalled();
      expect(coordonneesService.addCoordonneesToCollectionIfMissing).toHaveBeenCalledWith(coordonneeActuelleCollection, coordonneeActuelle);
      expect(comp.coordonneeActuellesCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const vehicule: IVehicule = { id: 5417 };
      const coordonneeActuelle: ICoordonnees = { id: 26916 };
      vehicule.coordonneeActuelle = coordonneeActuelle;

      activatedRoute.data = of({ vehicule });
      comp.ngOnInit();

      expect(comp.coordonneeActuellesCollection).toContainEqual(coordonneeActuelle);
      expect(comp.vehicule).toEqual(vehicule);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVehicule>>();
      const vehicule = { id: 32197 };
      jest.spyOn(vehiculeFormService, 'getVehicule').mockReturnValue(vehicule);
      jest.spyOn(vehiculeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vehicule });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: vehicule }));
      saveSubject.complete();

      // THEN
      expect(vehiculeFormService.getVehicule).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(vehiculeService.update).toHaveBeenCalledWith(expect.objectContaining(vehicule));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVehicule>>();
      const vehicule = { id: 32197 };
      jest.spyOn(vehiculeFormService, 'getVehicule').mockReturnValue({ id: null });
      jest.spyOn(vehiculeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vehicule: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: vehicule }));
      saveSubject.complete();

      // THEN
      expect(vehiculeFormService.getVehicule).toHaveBeenCalled();
      expect(vehiculeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IVehicule>>();
      const vehicule = { id: 32197 };
      jest.spyOn(vehiculeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ vehicule });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(vehiculeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCoordonnees', () => {
      it('should forward to coordonneesService', () => {
        const entity = { id: 26916 };
        const entity2 = { id: 13712 };
        jest.spyOn(coordonneesService, 'compareCoordonnees');
        comp.compareCoordonnees(entity, entity2);
        expect(coordonneesService.compareCoordonnees).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
