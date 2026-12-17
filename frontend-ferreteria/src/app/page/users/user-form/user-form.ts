
import { Component, OnInit, inject } from '@angular/core';

import {
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators
} from '@angular/forms';

import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { ButtonModule } from 'primeng/button';

import { InputTextModule } from 'primeng/inputtext';

import { UserRole } from '../../../api/models/auth.model';

import {
    RequestUserRegister,
    RequestUserUpdate
} from '../../../api/models/user.model';

import { UserApiService } from '../../../api/services/user-api.service';

import { MessageService } from 'primeng/api';

@Component({
    selector: 'app-user-form',
    standalone: true,
    imports: [
        ReactiveFormsModule,
        RouterLink,
        ButtonModule,
        InputTextModule
    ],
    templateUrl: './user-form.html',
    styleUrl: './user-form.css'
})
export class UserForm implements OnInit {

    private readonly userApi = inject(UserApiService);

    private readonly route = inject(ActivatedRoute);

    private readonly router = inject(Router);

    private readonly messageService = inject(MessageService);

    idUser: string | null = null;

    loadingData = false;

    saving = false;

    errorMessage = '';

    readonly roles: { label: string; value: UserRole }[] = [
    { label: 'Administrador', value: 'ADMIN' },
    { label: 'Vendedor', value: 'VENDEDOR' }
];

    form = new FormGroup({

        firstName: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required,
                Validators.maxLength(70)
            ]

        }),

        surName: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required,
                Validators.maxLength(70)
            ]

        }),

        email: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required,
                Validators.email,
                Validators.maxLength(100)
            ]

        }),

        role: new FormControl<UserRole>('VENDEDOR', {

            nonNullable: true,

            validators: [
                Validators.required
            ]

        }),

        password: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required,
                Validators.minLength(8),
                Validators.maxLength(72)
            ]

        })

    });

    ngOnInit(): void {

        this.idUser = this.route.snapshot.paramMap.get('idUser');

        if (this.idUser) {

            // EN EDICION NO SE SOLICITA CONTRASEÑA

            this.form.controls.password.clearValidators();

            this.form.controls.password.updateValueAndValidity();

            this.loadUser();

        }

    }

    // ==========================================
    // CARGAR USUARIO PARA EDICION
    // ==========================================

    loadUser(): void {

        if (!this.idUser) {
            return;
        }

        this.loadingData = true;

        this.userApi.getById(this.idUser).subscribe({

            next: (user) => {

                this.form.patchValue({

                    firstName: user.firstName ?? '',

                    surName: user.surName ?? '',

                    email: user.email ?? '',

                    role: user.role ?? 'VENDEDOR'

                });

                this.loadingData = false;

            },

            error: (error: HttpErrorResponse) => {

                this.loadingData = false;

                this.errorMessage =
                    error.error?.listMessage?.[0] ??
                    error.error?.detail ??
                    error.error?.message ??
                    'No se pudo cargar el usuario.';

            }

        });

    }

    // ==========================================
    // GUARDAR USUARIO
    // ==========================================

    onSubmit(): void {

        this.errorMessage = '';

        if (this.form.invalid) {

            this.form.markAllAsTouched();

            return;
        }

        const data = this.form.getRawValue();

        if (this.idUser) {

            const request: RequestUserUpdate = {

                firstName: data.firstName.trim(),

                surName: data.surName.trim(),

                email: data.email.trim(),

                role: data.role

            };

            this.updateUser(request);

        } else {

            const request: RequestUserRegister = {

                firstName: data.firstName.trim(),

                surName: data.surName.trim(),

                email: data.email.trim(),

                password: data.password,

                role: data.role

            };

            this.registerUser(request);

        }

    }

    // ==========================================
    // REGISTRAR USUARIO
    // ==========================================

    private registerUser(request: RequestUserRegister): void {

        this.saving = true;

        this.userApi.register(request).subscribe({

            next: () => {

                this.saving = false;

                this.messageService.add({

                    severity: 'success',

                    summary: 'Usuario registrado',

                    detail: 'El usuario se creó correctamente.'

                });

                void this.router.navigate(['/admin/users']);

            },

            error: (error: HttpErrorResponse) => {

                this.handleError(error);

            }

        });

    }

    // ==========================================
    // ACTUALIZAR USUARIO
    // ==========================================

    private updateUser(request: RequestUserUpdate): void {

        if (!this.idUser) {
            return;
        }

        this.saving = true;

        this.userApi.update(this.idUser, request).subscribe({

            next: () => {

                this.saving = false;

                this.messageService.add({

                    severity: 'success',

                    summary: 'Usuario actualizado',

                    detail: 'Los datos se actualizaron correctamente.'

                });

                void this.router.navigate(['/admin/users']);

            },

            error: (error: HttpErrorResponse) => {

                this.handleError(error);

            }

        });

    }

    // ==========================================
    // MANEJO DE ERRORES
    // ==========================================

    private handleError(error: HttpErrorResponse): void {

        this.saving = false;

        this.errorMessage =
            error.error?.listMessage?.[0] ??
            error.error?.detail ??
            error.error?.message ??
            'No fue posible completar la operación.';

    }

}
