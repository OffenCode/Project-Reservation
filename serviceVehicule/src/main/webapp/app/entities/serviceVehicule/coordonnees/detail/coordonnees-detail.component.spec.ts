import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { CoordonneesDetailComponent } from './coordonnees-detail.component';

describe('Coordonnees Management Detail Component', () => {
  let comp: CoordonneesDetailComponent;
  let fixture: ComponentFixture<CoordonneesDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CoordonneesDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./coordonnees-detail.component').then(m => m.CoordonneesDetailComponent),
              resolve: { coordonnees: () => of({ id: 26916 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(CoordonneesDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CoordonneesDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load coordonnees on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', CoordonneesDetailComponent);

      // THEN
      expect(instance.coordonnees()).toEqual(expect.objectContaining({ id: 26916 }));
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
