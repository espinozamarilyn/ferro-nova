import { inject, Injectable } from '@angular/core';
import { from, Observable } from 'rxjs';

import { Api } from '../../api-generated/api';
import { getMe } from '../../api-generated/fn/user-controller/get-me';
import { getAll } from '../../api-generated/fn/user-controller/get-all';
import { getById } from '../../api-generated/fn/user-controller/get-by-id';
import { register } from '../../api-generated/fn/user-controller/register';
import { update } from '../../api-generated/fn/user-controller/update';
import { changeStatus } from '../../api-generated/fn/user-controller/change-status';
import { changePassword } from '../../api-generated/fn/user-controller/change-password';

import type { UserData } from '../models/auth.model';
import type {
    RequestUserChangePassword,
    RequestUserRegister,
    RequestUserStatusUpdate,
    RequestUserUpdate,
    ResponseMessage
} from '../models/user.model';

@Injectable({
    providedIn: 'root'
})
export class UserApiService {

    private readonly api = inject(Api);

    // CONSULTAR USUARIO AUTENTICADO
    getMe(): Observable<UserData> {
        return from(this.api.invoke(getMe, {}));
    }

    // LISTAR USUARIOS
    getAll(): Observable<UserData[]> {
        return from(this.api.invoke(getAll, {}));
    }

    // CONSULTAR USUARIO POR ID
    getById(idUser: string): Observable<UserData> {
        return from(this.api.invoke(getById, { idUser }));
    }

    // REGISTRAR USUARIO
    register(request: RequestUserRegister): Observable<UserData> {
        return from(this.api.invoke(register, { body: request }));
    }

    // ACTUALIZAR USUARIO
    update(
        idUser: string,
        request: RequestUserUpdate
    ): Observable<UserData> {
        return from(this.api.invoke(update, { idUser, body: request }));
    }

    // ACTIVAR O DESACTIVAR USUARIO
    changeStatus(
        idUser: string,
        request: RequestUserStatusUpdate
    ): Observable<ResponseMessage> {
        return from(this.api.invoke(changeStatus, { idUser, body: request }));
    }

    // CAMBIAR CONTRASEÑA
    changePassword(
        request: RequestUserChangePassword
    ): Observable<ResponseMessage> {
        return from(this.api.invoke(changePassword, { body: request }));
    }
}
