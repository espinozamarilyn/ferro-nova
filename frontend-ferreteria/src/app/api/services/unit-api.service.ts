import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';
import {
    getAll1,
    type GetAll1$Params
} from '../../api-generated/fn/unit-controller/get-all-1';
import { getById1 } from '../../api-generated/fn/unit-controller/get-by-id-1';
import { insert } from '../../api-generated/fn/unit-controller/insert';
import { update1 } from '../../api-generated/fn/unit-controller/update-1';

import type { RequestUnitInsert } from '../../api-generated/models/request-unit-insert';
import type { ResponseUnitData } from '../../api-generated/models/response-unit-data';

@Injectable({
    providedIn: 'root'
})
export class UnitApiService {

    private readonly api = inject(Api);

    // LISTAR Y FILTRAR UNIDADES
    getAll(params?: GetAll1$Params): Observable<ResponseUnitData[]> {
        return from(this.api.invoke(getAll1, params ?? {}));
    }

    // CONSULTAR UNIDAD POR ID
    getById(idUnit: string): Observable<ResponseUnitData> {
        return from(this.api.invoke(getById1, { idUnit }));
    }

    // REGISTRAR UNIDAD
    insert(request: RequestUnitInsert): Observable<ResponseUnitData> {
        return from(this.api.invoke(insert, { body: request }));
    }

    // ACTUALIZAR UNIDAD
    update(
        idUnit: string,
        request: RequestUnitInsert
    ): Observable<ResponseUnitData> {
        return from(this.api.invoke(update1, { idUnit, body: request }));
    }
}
