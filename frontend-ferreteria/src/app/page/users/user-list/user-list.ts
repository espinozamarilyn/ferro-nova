
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';

import { DatePipe } from '@angular/common';

import { RouterLink } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { MessageService } from 'primeng/api';

import { ButtonModule } from 'primeng/button';

import { InputTextModule } from 'primeng/inputtext';

import { UserData } from '../../../api/models/auth.model';

import { UserApiService } from '../../../api/services/user-api.service';

import { AuthService } from '../../../security/auth.service';

@Component({
    selector: 'app-user-list',
    standalone: true,
    imports: [
        DatePipe,
        RouterLink,
        ButtonModule,
        InputTextModule
    ],
    templateUrl: './user-list.html',
    styleUrl: './user-list.css'
})
export class UserList implements OnInit {

    private readonly userApi = inject(UserApiService);

    private readonly authService = inject(AuthService);

    private readonly messageService = inject(MessageService);

    private readonly cdr = inject(ChangeDetectorRef);

    users: UserData[] = [];

    searchTerm = '';

    loading = false;

    errorMessage = '';

    ngOnInit(): void {
        this.loadUsers();
    }

    // ==========================================
    // LISTAR USUARIOS
    // ==========================================

    loadUsers(): void {

    this.loading = true;

    this.errorMessage = '';

    this.cdr.markForCheck();

    this.userApi.getAll().subscribe({

        next: (response) => {

            this.users = response ?? [];

            this.loading = false;

            this.cdr.markForCheck();

        },

        error: (error: HttpErrorResponse) => {

            this.loading = false;

            this.errorMessage =
                error.error?.listMessage?.[0] ??
                error.error?.detail ??
                error.error?.message ??
                'No se pudieron cargar los usuarios.';

            this.cdr.markForCheck();

        }

    });

    }

    // ==========================================
    // BUSCAR USUARIOS
    // ==========================================

    get filteredUsers(): UserData[] {

        const term = this.searchTerm.trim().toLowerCase();

        if (!term) {
            return this.users;
        }

        return this.users.filter(user => {

            return (
                (user.firstName ?? '').toLowerCase().includes(term) ||
                (user.surName ?? '').toLowerCase().includes(term) ||
                (user.email ?? '').toLowerCase().includes(term) ||
                (user.role ?? '').toLowerCase().includes(term)
            );

        });

    }

    // ==========================================
    // IDENTIFICAR USUARIO ACTUAL
    // ==========================================

    isCurrentUser(user: UserData): boolean {

        return !!user.idUser && user.idUser === this.authService.user()?.idUser;

    }

    // ==========================================
    // ACTIVAR / DESACTIVAR USUARIO
    // ==========================================

    changeStatus(user: UserData): void {

        if (!user.idUser) {
            this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: 'No se encontró el identificador del usuario.'
            });
            return;
        }

        if (this.isCurrentUser(user) && user.status) {

            this.messageService.add({

                severity: 'warn',

                summary: 'Operación no permitida',

                detail: 'No puedes desactivar tu propia cuenta.'

            });

            return;

        }

        const action = user.status ? 'desactivar' : 'activar';

        const confirmed = window.confirm(
            `¿Estás seguro de ${action} al usuario ${user.email}?`
        );

        if (!confirmed) {
            return;
        }

        this.userApi.changeStatus(

            user.idUser,

            {
                status: !user.status
            }

        ).subscribe({

            next: (response) => {

                this.messageService.add({

                    severity: 'success',

                    summary: 'Operación exitosa',

                    detail: response.listMessage?.[0] ??
                        'Estado del usuario actualizado.'

                });

                this.loadUsers();

            },

            error: (error: HttpErrorResponse) => {

                this.messageService.add({

                    severity: 'error',

                    summary: 'Error',

                    detail:
                        error.error?.listMessage?.[0] ??
                        error.error?.detail ??
                        error.error?.message ??
                        'No se pudo cambiar el estado del usuario.'

                });

            }

        });

    }

}
