import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';

import {
    getAll3,
    type GetAll3$Params
} from '../../api-generated/fn/inventory-controller/get-all-3';

import { registerMovement } from '../../api-generated/fn/inventory-controller/register-movement';

import type { RequestInventoryMovement } from '../../api-generated/models/request-inventory-movement';
import type { ResponseInventoryMovement } from '../../api-generated/models/response-inventory-movement';

@Injectable({
    providedIn: 'root'
})
export class InventoryApiService {

    private readonly api = inject(Api);

    // CONSULTAR HISTORIAL DE MOVIMIENTOS
    getAll(params?: GetAll3$Params): Observable<ResponseInventoryMovement[]> {
        return from(this.api.invoke(getAll3, params ?? {}));
    }

    // REGISTRAR MOVIMIENTO DE INVENTARIO
    registerMovement(
        request: RequestInventoryMovement
    ): Observable<ResponseInventoryMovement> {
        return from(this.api.invoke(registerMovement, { body: request }));
    }
}