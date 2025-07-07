import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { ICoordonnees } from 'app/entities/serviceReservation/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/serviceReservation/coordonnees/service/coordonnees.service';
import { ZoneService } from '../service/zone.service';
import { IZone } from '../zone.model';
import { ZoneFormService } from './zone-form.service';

import { ZoneUpdateComponent } from './zone-update.component';

describe('Zone Management Update Component', () => {
  let comp: ZoneUpdateComponent;
  let fixture: ComponentFixture<ZoneUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let zoneFormService: ZoneFormService;
  let zoneService: ZoneService;
  let coordonneesService: CoordonneesService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ZoneUpdateComponent],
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
      .overrideTemplate(ZoneUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ZoneUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    zoneFormService = TestBed.inject(ZoneFormService);
    zoneService = TestBed.inject(ZoneService);
    coordonneesService = TestBed.inject(CoordonneesService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call coordonnees query and add missing value', () => {
      const zone: IZone = { id: 14486 };
      const coordonnees: ICoordonnees = { id: 26916 };
      zone.coordonnees = coordonnees;

      const coordonneesCollection: ICoordonnees[] = [{ id: 26916 }];
      jest.spyOn(coordonneesService, 'query').mockReturnValue(of(new HttpResponse({ body: coordonneesCollection })));
      const expectedCollection: ICoordonnees[] = [coordonnees, ...coordonneesCollection];
      jest.spyOn(coordonneesService, 'addCoordonneesToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ zone });
      comp.ngOnInit();

      expect(coordonneesService.query).toHaveBeenCalled();
      expect(coordonneesService.addCoordonneesToCollectionIfMissing).toHaveBeenCalledWith(coordonneesCollection, coordonnees);
      expect(comp.coordonneesCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const zone: IZone = { id: 14486 };
      const coordonnees: ICoordonnees = { id: 26916 };
      zone.coordonnees = coordonnees;

      activatedRoute.data = of({ zone });
      comp.ngOnInit();

      expect(comp.coordonneesCollection).toContainEqual(coordonnees);
      expect(comp.zone).toEqual(zone);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IZone>>();
      const zone = { id: 16756 };
      jest.spyOn(zoneFormService, 'getZone').mockReturnValue(zone);
      jest.spyOn(zoneService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ zone });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: zone }));
      saveSubject.complete();

      // THEN
      expect(zoneFormService.getZone).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(zoneService.update).toHaveBeenCalledWith(expect.objectContaining(zone));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IZone>>();
      const zone = { id: 16756 };
      jest.spyOn(zoneFormService, 'getZone').mockReturnValue({ id: null });
      jest.spyOn(zoneService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ zone: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: zone }));
      saveSubject.complete();

      // THEN
      expect(zoneFormService.getZone).toHaveBeenCalled();
      expect(zoneService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IZone>>();
      const zone = { id: 16756 };
      jest.spyOn(zoneService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ zone });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(zoneService.update).toHaveBeenCalled();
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
