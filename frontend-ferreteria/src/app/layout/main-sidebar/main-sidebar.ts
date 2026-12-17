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

import { AvatarModule } from 'primeng/avatar';

import { AuthService } from '../../security/auth.service';

interface NavItem {
    label: string;
    icon: string;
    route: string;
    exact?: boolean;
}

interface NavGroup {
    header: string;
    items: NavItem[];
}

@Component({
    selector: 'app-main-sidebar',
    standalone: true,
    imports: [
        RouterLink,
        AvatarModule
    ],
    templateUrl: './main-sidebar.html',
    styleUrl: './main-sidebar.css'
})
export class MainSidebar {

    private readonly authService = inject(AuthService);

    private readonly router = inject(Router);

    readonly navigate = output<void>();

    readonly user = this.authService.user;

    readonly displayName = this.authService.displayName;

    readonly initials = this.authService.initials;

    readonly roleLabel = computed(() =>
        this.user()?.role ??
        (this.authService.isAdmin() ? 'ADMIN' : 'VENDEDOR')
    );

    readonly groups = computed<NavGroup[]>(() => {

        const groups: NavGroup[] = [
            {
                header: 'Principal',
                items: [
                    {
                        label: 'Panel',
                        icon: 'pi pi-th-large',
                        route: '/admin',
                        exact: true
                    }
                ]
            },
            {
                header: 'Gestión',
                items: [
                    {
                        label: 'Productos',
                        icon: 'pi pi-box',
                        route: '/admin/products'
                    }
                ]
            }
        ];

        const managementGroup = groups.find(group =>
            group.items.some(item => item.route === '/admin/products')
        );

        managementGroup?.items.unshift({
            label: 'Ventas',
            icon: 'pi pi-shopping-cart',
            route: '/admin/sales'
        });
        if (this.authService.isAdmin()) {

            groups.push({
                header: 'Inventario',
                items: [
                    {
                        label: 'Movimientos',
                        icon: 'pi pi-history',
                        route: '/admin/inventory'
                    }
                ]
            });

            groups.push({
                header: 'Administración',
                items: [
                    {
                        label: 'Usuarios',
                        icon: 'pi pi-users',
                        route: '/admin/users'
                    }
                ]
            });

        }

        return groups;
    });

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

    isActive(item: NavItem): boolean {

        const url = this.currentUrl().split('?')[0];

        if (item.exact) {
            return url === item.route;
        }

        return url.startsWith(item.route);
    }

    onItemClick(): void {
        this.navigate.emit();
    }
}