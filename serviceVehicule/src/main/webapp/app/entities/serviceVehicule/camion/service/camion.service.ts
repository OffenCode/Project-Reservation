import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICamion, NewCamion } from '../camion.model';

export type PartialUpdateCamion = Partial<ICamion> & Pick<ICamion, 'id'>;

export type EntityResponseType = HttpResponse<ICamion>;
export type EntityArrayResponseType = HttpResponse<ICamion[]>;

@Injectable({ providedIn: 'root' })
export class CamionService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/camions', 'servicevehicule');

  create(camion: NewCamion): Observable<EntityResponseType> {
    return this.http.post<ICamion>(this.resourceUrl, camion, { observe: 'response' });
  }

  update(camion: ICamion): Observable<EntityResponseType> {
    return this.http.put<ICamion>(`${this.resourceUrl}/${this.getCamionIdentifier(camion)}`, camion, { observe: 'response' });
  }

  partialUpdate(camion: PartialUpdateCamion): Observable<EntityResponseType> {
    return this.http.patch<ICamion>(`${this.resourceUrl}/${this.getCamionIdentifier(camion)}`, camion, { observe: 'response' });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<ICamion>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<ICamion[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCamionIdentifier(camion: Pick<ICamion, 'id'>): number {
    return camion.id;
  }

  compareCamion(o1: Pick<ICamion, 'id'> | null, o2: Pick<ICamion, 'id'> | null): boolean {
    return o1 && o2 ? this.getCamionIdentifier(o1) === this.getCamionIdentifier(o2) : o1 === o2;
  }

  addCamionToCollectionIfMissing<Type extends Pick<ICamion, 'id'>>(
    camionCollection: Type[],
    ...camionsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const camions: Type[] = camionsToCheck.filter(isPresent);
    if (camions.length > 0) {
      const camionCollectionIdentifiers = camionCollection.map(camionItem => this.getCamionIdentifier(camionItem));
      const camionsToAdd = camions.filter(camionItem => {
        const camionIdentifier = this.getCamionIdentifier(camionItem);
        if (camionCollectionIdentifiers.includes(camionIdentifier)) {
          return false;
        }
        camionCollectionIdentifiers.push(camionIdentifier);
        return true;
      });
      return [...camionsToAdd, ...camionCollection];
    }
    return camionCollection;
  }
}
