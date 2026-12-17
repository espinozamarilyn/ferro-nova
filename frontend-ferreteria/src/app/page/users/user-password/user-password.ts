
import { Component, inject } from '@angular/core';

import {
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators
} from '@angular/forms';

import { RouterLink } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { ButtonModule } from 'primeng/button';

import { InputTextModule } from 'primeng/inputtext';

import { UserApiService } from '../../../api/services/user-api.service';

@Component({
    selector: 'app-user-password',
    standalone: true,
    imports: [
        ReactiveFormsModule,
        RouterLink,
        ButtonModule,
        InputTextModule
    ],
    templateUrl: './user-password.html',
    styleUrl: './user-password.css'
})
export class UserPassword {

    private readonly userApi = inject(UserApiService);

    loading = false;

    errorMessage = '';

    successMessage = '';

    form = new FormGroup({

        currentPassword: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required
            ]

        }),

        newPassword: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required,
                Validators.minLength(8),
                Validators.maxLength(72)
            ]

        }),

        confirmPassword: new FormControl('', {

            nonNullable: true,

            validators: [
                Validators.required
            ]

        })

    });

    // ==========================================
    // CAMBIAR CONTRASEÑA
    // ==========================================

    onSubmit(): void {

        this.errorMessage = '';

        this.successMessage = '';

        if (this.form.invalid) {

            this.form.markAllAsTouched();

            return;
        }

        const data = this.form.getRawValue();

        if (data.newPassword !== data.confirmPassword) {

            this.errorMessage =
                'La nueva contraseña y su confirmación no coinciden.';

            return;
        }

        if (data.currentPassword === data.newPassword) {

            this.errorMessage =
                'La nueva contraseña debe ser diferente a la actual.';

            return;
        }

        this.loading = true;

        this.userApi.changePassword({

            currentPassword: data.currentPassword,

            newPassword: data.newPassword

        }).subscribe({

            next: (response) => {

                this.loading = false;

                this.successMessage =
                    response.listMessage?.[0] ??
                    'Contraseña actualizada correctamente.';

                this.form.reset();

            },

            error: (error: HttpErrorResponse) => {

                this.loading = false;

                this.errorMessage =
                    error.error?.listMessage?.[0] ??
                    error.error?.detail ??
                    error.error?.message ??
                    'No fue posible actualizar la contraseña.';

            }

        });

    }

}
