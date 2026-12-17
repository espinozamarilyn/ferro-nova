import {
    Component,
    computed,
    inject,
    output
} from '@angular/core';

import { toSignal } from '@angular/core/rxjs-interop';

import {
    NavigationEnd,
    Router,
    RouterLink
} from '@angular/router';

import { filter, map } from 'rxjs';

import { ButtonModule } from 'primeng/button';
import { AvatarModule } from 'primeng/avatar';
import { MenuModule } from 'primeng/menu';
import { MenuItem, MessageService } from 'primeng/api';

import { AuthService } from '../../security/auth.service';

@Component({
    selector: 'app-main-topbar',
    standalone: true,
    imports: [
        RouterLink,
        ButtonModule,
        AvatarModule,
        MenuModule
    ],
    templateUrl: './main-topbar.html',
    styleUrl: './main-topbar.css'
})
export class MainTopbar {

    private readonly authService = inject(AuthService);

    private readonly router = inject(Router);

    private readonly messageService = inject(MessageService);

    readonly toggleNav = output<void>();

    readonly logoutRequest = output<void>();

    readonly displayName = this.authService.displayName;

    readonly initials = this.authService.initials;

    private readonly currentUrl = toSignal(
        this.router.events.pipe(
            filter(
                (event): event is NavigationEnd =>
                    event instanceof NavigationEnd
            ),
            map(() => this.router.url)
        ),
        {
            initialValue: this.router.url
        }
    );

    readonly breadcrumb = computed(() => {

        const url = this.currentUrl().split('?')[0];

        const labels: Record<string, string> = {
            admin: 'Panel',
            users: 'Usuarios',
            new: 'Nuevo usuario',
            password: 'Cambiar contraseña',
            edit: 'Editar usuario'
        };

        const segments = url
            .split('/')
            .filter(Boolean);

        const crumbs: {
            label: string;
            url?: string;
        }[] = [
            {
                label: 'Inicio',
                url: '/admin'
            }
        ];

        const relevantSegments = segments.filter(
            segment => segment !== 'admin'
        );

        if (relevantSegments.length === 0) {
            crumbs.push({ label: 'Panel' });
            return crumbs;
        }

        relevantSegments.forEach((segment, index) => {

            crumbs.push({
                label: labels[segment] ?? 'Detalle',
                url: index < relevantSegments.length - 1
                    ? '/admin/' + relevantSegments
                        .slice(0, index + 1)
                        .join('/')
                    : undefined
            });

        });

        return crumbs;
    });

    readonly profileItems: MenuItem[] = [

        {
            label: 'Cerrar sesión',
            icon: 'pi pi-sign-out',
            command: () => this.logoutRequest.emit()
        }

    ];

    notify(): void {

        this.messageService.add({
            severity: 'info',
            summary: 'Notificaciones',
            detail: 'No tienes notificaciones pendientes.',
            life: 3000
        });

    }
}