import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IChauffeur } from '../chauffeur.model';
import { ChauffeurService } from '../service/chauffeur.service';

const chauffeurResolve = (route: ActivatedRouteSnapshot): Observable<null | IChauffeur> => {
  const id = route.params.id;
  if (id) {
    return inject(ChauffeurService)
      .find(id)
      .pipe(
        mergeMap((chauffeur: HttpResponse<IChauffeur>) => {
          if (chauffeur.body) {
            return of(chauffeur.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default chauffeurResolve;
