import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICoordonnees } from '../coordonnees.model';
import { CoordonneesService } from '../service/coordonnees.service';

const coordonneesResolve = (route: ActivatedRouteSnapshot): Observable<null | ICoordonnees> => {
  const id = route.params.id;
  if (id) {
    return inject(CoordonneesService)
      .find(id)
      .pipe(
        mergeMap((coordonnees: HttpResponse<ICoordonnees>) => {
          if (coordonnees.body) {
            return of(coordonnees.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default coordonneesResolve;
