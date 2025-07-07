import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICoordonnees, NewCoordonnees } from '../coordonnees.model';

export type PartialUpdateCoordonnees = Partial<ICoordonnees> & Pick<ICoordonnees, 'id'>;

type RestOf<T extends ICoordonnees | NewCoordonnees> = Omit<T, 'timestamp'> & {
  timestamp?: string | null;
};

export type RestCoordonnees = RestOf<ICoordonnees>;

export type NewRestCoordonnees = RestOf<NewCoordonnees>;

export type PartialUpdateRestCoordonnees = RestOf<PartialUpdateCoordonnees>;

export type EntityResponseType = HttpResponse<ICoordonnees>;
export type EntityArrayResponseType = HttpResponse<ICoordonnees[]>;

@Injectable({ providedIn: 'root' })
export class CoordonneesService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/coordonnees', 'servicereservation');

  create(coordonnees: NewCoordonnees): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(coordonnees);
    return this.http
      .post<RestCoordonnees>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(coordonnees: ICoordonnees): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(coordonnees);
    return this.http
      .put<RestCoordonnees>(`${this.resourceUrl}/${this.getCoordonneesIdentifier(coordonnees)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(coordonnees: PartialUpdateCoordonnees): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(coordonnees);
    return this.http
      .patch<RestCoordonnees>(`${this.resourceUrl}/${this.getCoordonneesIdentifier(coordonnees)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestCoordonnees>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCoordonnees[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCoordonneesIdentifier(coordonnees: Pick<ICoordonnees, 'id'>): number {
    return coordonnees.id;
  }

  compareCoordonnees(o1: Pick<ICoordonnees, 'id'> | null, o2: Pick<ICoordonnees, 'id'> | null): boolean {
    return o1 && o2 ? this.getCoordonneesIdentifier(o1) === this.getCoordonneesIdentifier(o2) : o1 === o2;
  }

  addCoordonneesToCollectionIfMissing<Type extends Pick<ICoordonnees, 'id'>>(
    coordonneesCollection: Type[],
    ...coordonneesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const coordonnees: Type[] = coordonneesToCheck.filter(isPresent);
    if (coordonnees.length > 0) {
      const coordonneesCollectionIdentifiers = coordonneesCollection.map(coordonneesItem => this.getCoordonneesIdentifier(coordonneesItem));
      const coordonneesToAdd = coordonnees.filter(coordonneesItem => {
        const coordonneesIdentifier = this.getCoordonneesIdentifier(coordonneesItem);
        if (coordonneesCollectionIdentifiers.includes(coordonneesIdentifier)) {
          return false;
        }
        coordonneesCollectionIdentifiers.push(coordonneesIdentifier);
        return true;
      });
      return [...coordonneesToAdd, ...coordonneesCollection];
    }
    return coordonneesCollection;
  }

  protected convertDateFromClient<T extends ICoordonnees | NewCoordonnees | PartialUpdateCoordonnees>(coordonnees: T): RestOf<T> {
    return {
      ...coordonnees,
      timestamp: coordonnees.timestamp?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restCoordonnees: RestCoordonnees): ICoordonnees {
    return {
      ...restCoordonnees,
      timestamp: restCoordonnees.timestamp ? dayjs(restCoordonnees.timestamp) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestCoordonnees>): HttpResponse<ICoordonnees> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestCoordonnees[]>): HttpResponse<ICoordonnees[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
