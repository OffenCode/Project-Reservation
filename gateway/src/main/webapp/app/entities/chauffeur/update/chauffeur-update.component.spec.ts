import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IProprietaire } from 'app/entities/proprietaire/proprietaire.model';
import { ProprietaireService } from 'app/entities/proprietaire/service/proprietaire.service';
import { IChauffeur } from '../chauffeur.model';
import { ChauffeurService } from '../service/chauffeur.service';
import { ChauffeurFormService } from './chauffeur-form.service';

import { ChauffeurUpdateComponent } from './chauffeur-update.component';

describe('Chauffeur Management Update Component', () => {
  let comp: ChauffeurUpdateComponent;
  let fixture: ComponentFixture<ChauffeurUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let chauffeurFormService: ChauffeurFormService;
  let chauffeurService: ChauffeurService;
  let userService: UserService;
  let proprietaireService: ProprietaireService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ChauffeurUpdateComponent],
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
      .overrideTemplate(ChauffeurUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ChauffeurUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    chauffeurFormService = TestBed.inject(ChauffeurFormService);
    chauffeurService = TestBed.inject(ChauffeurService);
    userService = TestBed.inject(UserService);
    proprietaireService = TestBed.inject(ProprietaireService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const chauffeur: IChauffeur = { id: 8705 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      chauffeur.user = user;

      const userCollection: IUser[] = [{ id: '1344246c-16a7-46d1-bb61-2043f965c8d5' }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chauffeur });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining),
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('should call Proprietaire query and add missing value', () => {
      const chauffeur: IChauffeur = { id: 8705 };
      const proprietaire: IProprietaire = { id: 6967 };
      chauffeur.proprietaire = proprietaire;

      const proprietaireCollection: IProprietaire[] = [{ id: 6967 }];
      jest.spyOn(proprietaireService, 'query').mockReturnValue(of(new HttpResponse({ body: proprietaireCollection })));
      const additionalProprietaires = [proprietaire];
      const expectedCollection: IProprietaire[] = [...additionalProprietaires, ...proprietaireCollection];
      jest.spyOn(proprietaireService, 'addProprietaireToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ chauffeur });
      comp.ngOnInit();

      expect(proprietaireService.query).toHaveBeenCalled();
      expect(proprietaireService.addProprietaireToCollectionIfMissing).toHaveBeenCalledWith(
        proprietaireCollection,
        ...additionalProprietaires.map(expect.objectContaining),
      );
      expect(comp.proprietairesSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const chauffeur: IChauffeur = { id: 8705 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      chauffeur.user = user;
      const proprietaire: IProprietaire = { id: 6967 };
      chauffeur.proprietaire = proprietaire;

      activatedRoute.data = of({ chauffeur });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContainEqual(user);
      expect(comp.proprietairesSharedCollection).toContainEqual(proprietaire);
      expect(comp.chauffeur).toEqual(chauffeur);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChauffeur>>();
      const chauffeur = { id: 32098 };
      jest.spyOn(chauffeurFormService, 'getChauffeur').mockReturnValue(chauffeur);
      jest.spyOn(chauffeurService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chauffeur });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: chauffeur }));
      saveSubject.complete();

      // THEN
      expect(chauffeurFormService.getChauffeur).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(chauffeurService.update).toHaveBeenCalledWith(expect.objectContaining(chauffeur));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChauffeur>>();
      const chauffeur = { id: 32098 };
      jest.spyOn(chauffeurFormService, 'getChauffeur').mockReturnValue({ id: null });
      jest.spyOn(chauffeurService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chauffeur: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: chauffeur }));
      saveSubject.complete();

      // THEN
      expect(chauffeurFormService.getChauffeur).toHaveBeenCalled();
      expect(chauffeurService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IChauffeur>>();
      const chauffeur = { id: 32098 };
      jest.spyOn(chauffeurService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ chauffeur });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(chauffeurService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
        const entity2 = { id: '1e61df13-b2d3-459d-875e-5607a4ccdbdb' };
        jest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareProprietaire', () => {
      it('should forward to proprietaireService', () => {
        const entity = { id: 6967 };
        const entity2 = { id: 10022 };
        jest.spyOn(proprietaireService, 'compareProprietaire');
        comp.compareProprietaire(entity, entity2);
        expect(proprietaireService.compareProprietaire).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
