import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';

import {
    getAll2,
    type GetAll2$Params
} from '../../api-generated/fn/product-controller/get-all-2';

import { getById2 } from '../../api-generated/fn/product-controller/get-by-id-2';
import { insert1 } from '../../api-generated/fn/product-controller/insert-1';
import { update2 } from '../../api-generated/fn/product-controller/update-2';
import { changeStatus1 } from '../../api-generated/fn/product-controller/change-status-1';

import type { RequestProductInsert } from '../../api-generated/models/request-product-insert';
import type { ResponseProductGetAll } from '../../api-generated/models/response-product-get-all';
import type { ResponseMessage } from '../../api-generated/models/response-message';

@Injectable({
    providedIn: 'root'
})
export class ProductApiService {

    private readonly api = inject(Api);

    // LISTAR Y FILTRAR PRODUCTOS
    getAll(params?: GetAll2$Params): Observable<ResponseProductGetAll[]> {
        return from(this.api.invoke(getAll2, params ?? {}));
    }

    // CONSULTAR PRODUCTO POR ID
    getById(idProduct: string): Observable<ResponseProductGetAll> {
        return from(this.api.invoke(getById2, { idProduct }));
    }

    // REGISTRAR PRODUCTO
    insert(request: RequestProductInsert): Observable<ResponseProductGetAll> {
        return from(this.api.invoke(insert1, { body: request }));
    }

    // ACTUALIZAR PRODUCTO
    update(
        idProduct: string,
        request: RequestProductInsert
    ): Observable<ResponseProductGetAll> {
        return from(this.api.invoke(update2, { idProduct, body: request }));
    }

    // ACTIVAR O DESACTIVAR PRODUCTO
    changeStatus(
        idProduct: string,
        status: boolean
    ): Observable<ResponseMessage> {
        return from(this.api.invoke(changeStatus1, { idProduct, status }));
    }
}