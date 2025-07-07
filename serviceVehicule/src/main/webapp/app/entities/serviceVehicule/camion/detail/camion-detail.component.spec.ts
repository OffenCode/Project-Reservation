import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { CamionDetailComponent } from './camion-detail.component';

describe('Camion Management Detail Component', () => {
  let comp: CamionDetailComponent;
  let fixture: ComponentFixture<CamionDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CamionDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./camion-detail.component').then(m => m.CamionDetailComponent),
              resolve: { camion: () => of({ id: 5968 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(CamionDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CamionDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load camion on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', CamionDetailComponent);

      // THEN
      expect(instance.camion()).toEqual(expect.objectContaining({ id: 5968 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      jest.spyOn(window.history, 'back');
      comp.previousState();
      expect(window.history.back).toHaveBeenCalled();
    });
  });
});
