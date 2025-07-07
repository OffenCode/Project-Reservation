import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICamion } from '../camion.model';
import { CamionService } from '../service/camion.service';

const camionResolve = (route: ActivatedRouteSnapshot): Observable<null | ICamion> => {
  const id = route.params.id;
  if (id) {
    return inject(CamionService)
      .find(id)
      .pipe(
        mergeMap((camion: HttpResponse<ICamion>) => {
          if (camion.body) {
            return of(camion.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default camionResolve;
