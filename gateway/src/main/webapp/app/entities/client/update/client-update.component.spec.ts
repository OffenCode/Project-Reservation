import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/service/user.service';
import { ICoordonnees } from 'app/entities/coordonnees/coordonnees.model';
import { CoordonneesService } from 'app/entities/coordonnees/service/coordonnees.service';
import { IAdmin } from 'app/entities/admin/admin.model';
import { AdminService } from 'app/entities/admin/service/admin.service';
import { IClient } from '../client.model';
import { ClientService } from '../service/client.service';
import { ClientFormService } from './client-form.service';

import { ClientUpdateComponent } from './client-update.component';

describe('Client Management Update Component', () => {
  let comp: ClientUpdateComponent;
  let fixture: ComponentFixture<ClientUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let clientFormService: ClientFormService;
  let clientService: ClientService;
  let userService: UserService;
  let coordonneesService: CoordonneesService;
  let adminService: AdminService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ClientUpdateComponent],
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
      .overrideTemplate(ClientUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(ClientUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    clientFormService = TestBed.inject(ClientFormService);
    clientService = TestBed.inject(ClientService);
    userService = TestBed.inject(UserService);
    coordonneesService = TestBed.inject(CoordonneesService);
    adminService = TestBed.inject(AdminService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const client: IClient = { id: 16836 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      client.user = user;

      const userCollection: IUser[] = [{ id: '1344246c-16a7-46d1-bb61-2043f965c8d5' }];
      jest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      jest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ client });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(expect.objectContaining),
      );
      expect(comp.usersSharedCollection).toEqual(expectedCollection);
    });

    it('should call coordonneeActuelle query and add missing value', () => {
      const client: IClient = { id: 16836 };
      const coordonneeActuelle: ICoordonnees = { id: 26916 };
      client.coordonneeActuelle = coordonneeActuelle;

      const coordonneeActuelleCollection: ICoordonnees[] = [{ id: 26916 }];
      jest.spyOn(coordonneesService, 'query').mockReturnValue(of(new HttpResponse({ body: coordonneeActuelleCollection })));
      const expectedCollection: ICoordonnees[] = [coordonneeActuelle, ...coordonneeActuelleCollection];
      jest.spyOn(coordonneesService, 'addCoordonneesToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ client });
      comp.ngOnInit();

      expect(coordonneesService.query).toHaveBeenCalled();
      expect(coordonneesService.addCoordonneesToCollectionIfMissing).toHaveBeenCalledWith(coordonneeActuelleCollection, coordonneeActuelle);
      expect(comp.coordonneeActuellesCollection).toEqual(expectedCollection);
    });

    it('should call Admin query and add missing value', () => {
      const client: IClient = { id: 16836 };
      const admin: IAdmin = { id: 19424 };
      client.admin = admin;

      const adminCollection: IAdmin[] = [{ id: 19424 }];
      jest.spyOn(adminService, 'query').mockReturnValue(of(new HttpResponse({ body: adminCollection })));
      const additionalAdmins = [admin];
      const expectedCollection: IAdmin[] = [...additionalAdmins, ...adminCollection];
      jest.spyOn(adminService, 'addAdminToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ client });
      comp.ngOnInit();

      expect(adminService.query).toHaveBeenCalled();
      expect(adminService.addAdminToCollectionIfMissing).toHaveBeenCalledWith(
        adminCollection,
        ...additionalAdmins.map(expect.objectContaining),
      );
      expect(comp.adminsSharedCollection).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const client: IClient = { id: 16836 };
      const user: IUser = { id: '1344246c-16a7-46d1-bb61-2043f965c8d5' };
      client.user = user;
      const coordonneeActuelle: ICoordonnees = { id: 26916 };
      client.coordonneeActuelle = coordonneeActuelle;
      const admin: IAdmin = { id: 19424 };
      client.admin = admin;

      activatedRoute.data = of({ client });
      comp.ngOnInit();

      expect(comp.usersSharedCollection).toContainEqual(user);
      expect(comp.coordonneeActuellesCollection).toContainEqual(coordonneeActuelle);
      expect(comp.adminsSharedCollection).toContainEqual(admin);
      expect(comp.client).toEqual(client);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IClient>>();
      const client = { id: 26282 };
      jest.spyOn(clientFormService, 'getClient').mockReturnValue(client);
      jest.spyOn(clientService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ client });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: client }));
      saveSubject.complete();

      // THEN
      expect(clientFormService.getClient).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(clientService.update).toHaveBeenCalledWith(expect.objectContaining(client));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IClient>>();
      const client = { id: 26282 };
      jest.spyOn(clientFormService, 'getClient').mockReturnValue({ id: null });
      jest.spyOn(clientService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ client: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: client }));
      saveSubject.complete();

      // THEN
      expect(clientFormService.getClient).toHaveBeenCalled();
      expect(clientService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IClient>>();
      const client = { id: 26282 };
      jest.spyOn(clientService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ client });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(clientService.update).toHaveBeenCalled();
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

    describe('compareCoordonnees', () => {
      it('should forward to coordonneesService', () => {
        const entity = { id: 26916 };
        const entity2 = { id: 13712 };
        jest.spyOn(coordonneesService, 'compareCoordonnees');
        comp.compareCoordonnees(entity, entity2);
        expect(coordonneesService.compareCoordonnees).toHaveBeenCalledWith(entity, entity2);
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
