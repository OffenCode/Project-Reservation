import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IAdmin } from 'app/entities/admin/admin.model';
import { AdminService } from 'app/entities/admin/service/admin.service';
import { IProprietaire } from '../proprietaire.model';
import { ProprietaireService } from '../service/proprietaire.service';
import { ProprietaireFormService } from './proprietaire-form.service';

import { ProprietaireUpdateComponent } from './proprietaire-update.component';

describe('Proprietaire Management Update Component', () => {
  let comp: ProprietaireUpdateComponent;
  let fixture: ComponentFixture<ProprietaireUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let proprietaireFormService: ProprietaireFormService;
  let proprietaireService: ProprietaireService;
  let userService: UserService;
  let adminService: AdminService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ProprietaireUpdateComponent],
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
      .overrideTemplate(ProprietaireUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ProprietaireUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    proprietaireFormService = TestBed.inject(ProprietaireFormService);
    proprietaireService = TestBed.inject(ProprietaireService);
    userService = TestBed.inject(UserService);
    adminService = TestBed.inject(AdminService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const proprietaire: IProprietaire = { id: 10022 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      proprietaire.user = user;

      const userCollection: IUser[] = [{ id: '1344246c-16a7-46d1-bb61-2043f965c8d5' }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ proprietaire });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining),
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('should call Admin query and add missing value', () => {
      const proprietaire: IProprietaire = { id: 10022 };
      const admin: IAdmin = { id: 19424 };
      proprietaire.admin = admin;

      const adminCollection: IAdmin[] = [{ id: 19424 }];
      jest.spyOn(adminService, 'query').mockReturnValue(of(new HttpResponse({ body: adminCollection })));
      const additionalAdmins = [admin];
      const expectedCollection: IAdmin[] = [...additionalAdmins, ...adminCollection];
      jest.spyOn(adminService, 'addAdminToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ proprietaire });
      comp.ngOnInit();

      expect(adminService.query).toHaveBeenCalled();
      expect(adminService.addAdminToCollectionIfMissing).toHaveBeenCalledWith(
        adminCollection,
        ...additionalAdmins.map(expect.objectContaining),
      );
      expect(comp.adminsSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const proprietaire: IProprietaire = { id: 10022 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      proprietaire.user = user;
      const admin: IAdmin = { id: 19424 };
      proprietaire.admin = admin;

      activatedRoute.data = of({ proprietaire });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContainEqual(user);
      expect(comp.adminsSharedCollection).toContainEqual(admin);
      expect(comp.proprietaire).toEqual(proprietaire);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProprietaire>>();
      const proprietaire = { id: 6967 };
      jest.spyOn(proprietaireFormService, 'getProprietaire').mockReturnValue(proprietaire);
      jest.spyOn(proprietaireService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ proprietaire });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: proprietaire }));
      saveSubject.complete();

      // THEN
      expect(proprietaireFormService.getProprietaire).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(proprietaireService.update).toHaveBeenCalledWith(expect.objectContaining(proprietaire));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProprietaire>>();
      const proprietaire = { id: 6967 };
      jest.spyOn(proprietaireFormService, 'getProprietaire').mockReturnValue({ id: null });
      jest.spyOn(proprietaireService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ proprietaire: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: proprietaire }));
      saveSubject.complete();

      // THEN
      expect(proprietaireFormService.getProprietaire).toHaveBeenCalled();
      expect(proprietaireService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IProprietaire>>();
      const proprietaire = { id: 6967 };
      jest.spyOn(proprietaireService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ proprietaire });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(proprietaireService.update).toHaveBeenCalled();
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

    describe('compareAdmin', () => {
      it('should forward to adminService', () => {
        const entity = { id: 19424 };
        const entity2 = { id: 11145 };
        jest.spyOn(adminService, 'compareAdmin');
        comp.compareAdmin(entity, entity2);
        expect(adminService.compareAdmin).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
