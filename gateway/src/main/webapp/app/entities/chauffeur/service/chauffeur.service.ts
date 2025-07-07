import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IChauffeur, NewChauffeur } from '../chauffeur.model';

export type PartialUpdateChauffeur = Partial<IChauffeur> & Pick<IChauffeur, 'id'>;

type RestOf<T extends IChauffeur | NewChauffeur> = Omit<T, 'dateNaissance'> & {
  dateNaissance?: string | null;
};

export type RestChauffeur = RestOf<IChauffeur>;

export type NewRestChauffeur = RestOf<NewChauffeur>;

export type PartialUpdateRestChauffeur = RestOf<PartialUpdateChauffeur>;

export type EntityResponseType = HttpResponse<IChauffeur>;
export type EntityArrayResponseType = HttpResponse<IChauffeur[]>;

@Injectable({ providedIn: 'root' })
export class ChauffeurService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/chauffeurs');

  create(chauffeur: NewChauffeur): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(chauffeur);
    return this.http
      .post<RestChauffeur>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(chauffeur: IChauffeur): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(chauffeur);
    return this.http
      .put<RestChauffeur>(`${this.resourceUrl}/${this.getChauffeurIdentifier(chauffeur)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(chauffeur: PartialUpdateChauffeur): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(chauffeur);
    return this.http
      .patch<RestChauffeur>(`${this.resourceUrl}/${this.getChauffeurIdentifier(chauffeur)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestChauffeur>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestChauffeur[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getChauffeurIdentifier(chauffeur: Pick<IChauffeur, 'id'>): number {
    return chauffeur.id;
  }

  compareChauffeur(o1: Pick<IChauffeur, 'id'> | null, o2: Pick<IChauffeur, 'id'> | null): boolean {
    return o1 && o2 ? this.getChauffeurIdentifier(o1) === this.getChauffeurIdentifier(o2) : o1 === o2;
  }

  addChauffeurToCollectionIfMissing<Type extends Pick<IChauffeur, 'id'>>(
    chauffeurCollection: Type[],
    ...chauffeursToCheck: (Type | null | undefined)[]
  ): Type[] {
    const chauffeurs: Type[] = chauffeursToCheck.filter(isPresent);
    if (chauffeurs.length > 0) {
      const chauffeurCollectionIdentifiers = chauffeurCollection.map(chauffeurItem => this.getChauffeurIdentifier(chauffeurItem));
      const chauffeursToAdd = chauffeurs.filter(chauffeurItem => {
        const chauffeurIdentifier = this.getChauffeurIdentifier(chauffeurItem);
        if (chauffeurCollectionIdentifiers.includes(chauffeurIdentifier)) {
          return false;
        }
        chauffeurCollectionIdentifiers.push(chauffeurIdentifier);
        return true;
      });
      return [...chauffeursToAdd, ...chauffeurCollection];
    }
    return chauffeurCollection;
  }

  protected convertDateFromClient<T extends IChauffeur | NewChauffeur | PartialUpdateChauffeur>(chauffeur: T): RestOf<T> {
    return {
      ...chauffeur,
      dateNaissance: chauffeur.dateNaissance?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restChauffeur: RestChauffeur): IChauffeur {
    return {
      ...restChauffeur,
      dateNaissance: restChauffeur.dateNaissance ? dayjs(restChauffeur.dateNaissance) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestChauffeur>): HttpResponse<IChauffeur> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestChauffeur[]>): HttpResponse<IChauffeur[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
