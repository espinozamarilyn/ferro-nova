import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';
import {
    getAll4,
    type GetAll4$Params
} from '../../api-generated/fn/category-controller/get-all-4';
import { getById3 } from '../../api-generated/fn/category-controller/get-by-id-3';
import { insert2 } from '../../api-generated/fn/category-controller/insert-2';
import { update3 } from '../../api-generated/fn/category-controller/update-3';
import { changeStatus2 } from '../../api-generated/fn/category-controller/change-status-2';

import type { RequestCategoryInsert } from '../../api-generated/models/request-category-insert';
import type { RequestCategoryStatusUpdate } from '../../api-generated/models/request-category-status-update';
import type { ResponseCategoryData } from '../../api-generated/models/response-category-data';
import type { ResponseMessage } from '../../api-generated/models/response-message';

@Injectable({
    providedIn: 'root'
})
export class CategoryApiService {

    private readonly api = inject(Api);

    // LISTAR Y FILTRAR CATEGORÍAS
    getAll(params?: GetAll4$Params): Observable<ResponseCategoryData[]> {
        return from(this.api.invoke(getAll4, params ?? {}));
    }

    // CONSULTAR CATEGORÍA POR ID
    getById(idCategory: string): Observable<ResponseCategoryData> {
        return from(this.api.invoke(getById3, { idCategory }));
    }

    // REGISTRAR CATEGORÍA
    insert(request: RequestCategoryInsert): Observable<ResponseCategoryData> {
        return from(this.api.invoke(insert2, { body: request }));
    }

    // ACTUALIZAR CATEGORÍA
    update(
        idCategory: string,
        request: RequestCategoryInsert
    ): Observable<ResponseCategoryData> {
        return from(this.api.invoke(update3, { idCategory, body: request }));
    }

    // ACTIVAR O DESACTIVAR CATEGORÍA
    changeStatus(
        idCategory: string,
        request: RequestCategoryStatusUpdate
    ): Observable<ResponseMessage> {
        return from(this.api.invoke(changeStatus2, { idCategory, body: request }));
    }
}