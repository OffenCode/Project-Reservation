import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { CoordonneesService } from '../service/coordonnees.service';
import { ICoordonnees } from '../coordonnees.model';
import { CoordonneesFormService } from './coordonnees-form.service';

import { CoordonneesUpdateComponent } from './coordonnees-update.component';

describe('Coordonnees Management Update Component', () => {
  let comp: CoordonneesUpdateComponent;
  let fixture: ComponentFixture<CoordonneesUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let coordonneesFormService: CoordonneesFormService;
  let coordonneesService: CoordonneesService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [CoordonneesUpdateComponent],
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
      .overrideTemplate(CoordonneesUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CoordonneesUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    coordonneesFormService = TestBed.inject(CoordonneesFormService);
    coordonneesService = TestBed.inject(CoordonneesService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const coordonnees: ICoordonnees = { id: 13712 };

      activatedRoute.data = of({ coordonnees });
      comp.ngOnInit();

      expect(comp.coordonnees).toEqual(coordonnees);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICoordonnees>>();
      const coordonnees = { id: 26916 };
      jest.spyOn(coordonneesFormService, 'getCoordonnees').mockReturnValue(coordonnees);
      jest.spyOn(coordonneesService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ coordonnees });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: coordonnees }));
      saveSubject.complete();

      // THEN
      expect(coordonneesFormService.getCoordonnees).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(coordonneesService.update).toHaveBeenCalledWith(expect.objectContaining(coordonnees));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICoordonnees>>();
      const coordonnees = { id: 26916 };
      jest.spyOn(coordonneesFormService, 'getCoordonnees').mockReturnValue({ id: null });
      jest.spyOn(coordonneesService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ coordonnees: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: coordonnees }));
      saveSubject.complete();

      // THEN
      expect(coordonneesFormService.getCoordonnees).toHaveBeenCalled();
      expect(coordonneesService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICoordonnees>>();
      const coordonnees = { id: 26916 };
      jest.spyOn(coordonneesService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ coordonnees });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(coordonneesService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
