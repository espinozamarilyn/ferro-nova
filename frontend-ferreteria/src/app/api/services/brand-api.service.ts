import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';
import {
    getAll5,
    type GetAll5$Params
} from '../../api-generated/fn/brand-controller/get-all-5';
import { getById4 } from '../../api-generated/fn/brand-controller/get-by-id-4';
import { insert3 } from '../../api-generated/fn/brand-controller/insert-3';
import { update4 } from '../../api-generated/fn/brand-controller/update-4';
import { changeStatus3 } from '../../api-generated/fn/brand-controller/change-status-3';

import type { RequestBrandInsert } from '../../api-generated/models/request-brand-insert';
import type { RequestBrandStatusUpdate } from '../../api-generated/models/request-brand-status-update';
import type { ResponseBrandData } from '../../api-generated/models/response-brand-data';
import type { ResponseMessage } from '../../api-generated/models/response-message';

@Injectable({
    providedIn: 'root'
})
export class BrandApiService {

    private readonly api = inject(Api);

    // LISTAR Y FILTRAR MARCAS
    getAll(params?: GetAll5$Params): Observable<ResponseBrandData[]> {
        return from(this.api.invoke(getAll5, params ?? {}));
    }

    // CONSULTAR MARCA POR ID
    getById(idBrand: string): Observable<ResponseBrandData> {
        return from(this.api.invoke(getById4, { idBrand }));
    }

    // REGISTRAR MARCA
    insert(request: RequestBrandInsert): Observable<ResponseBrandData> {
        return from(this.api.invoke(insert3, { body: request }));
    }

    // ACTUALIZAR MARCA
    update(
        idBrand: string,
        request: RequestBrandInsert
    ): Observable<ResponseBrandData> {
        return from(this.api.invoke(update4, { idBrand, body: request }));
    }

    // ACTIVAR O DESACTIVAR MARCA
    changeStatus(
        idBrand: string,
        request: RequestBrandStatusUpdate
    ): Observable<ResponseMessage> {
        return from(this.api.invoke(changeStatus3, { idBrand, body: request }));
    }
}