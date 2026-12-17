import { Routes } from '@angular/router';

import { authGuard } from './security/auth.guard';
import { roleGuard } from './security/role.guard';

export const routes: Routes = [

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    {
        path: 'login',
        loadComponent: () =>
            import('./page/auth/login/login')
                .then(m => m.Login)
    },

    {
        path: 'initial-admin',
        pathMatch: 'full',
        redirectTo: 'login'
    },

    // ==========================================
    // APLICACIÓN PRIVADA
    // ==========================================

    {
        path: 'admin',

        canActivate: [authGuard],

        loadComponent: () =>
            import('./layout/main-layout/main-layout')
                .then(m => m.MainLayout),

        children: [

            // Panel principal
            {
                path: '',
                pathMatch: 'full',
                loadComponent: () =>
                    import('./page/admin/admin-dashboard/admin-dashboard')
                        .then(m => m.AdminDashboard)
            },

            // ==========================================
            // PRODUCTOS
            // ==========================================

            // Listar productos: ADMIN y VENDEDOR
            {
                path: 'sales',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN', 'VENDEDOR'] },
                loadComponent: () =>
                    import('./page/sales/sales-point/sales-point')
                        .then(m => m.SalesPoint)
            },
            {
                path: 'products',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN', 'VENDEDOR'] },
                loadComponent: () =>
                    import('./page/products/product-list/product-list')
                        .then(m => m.ProductList)
            },

            // Registrar producto: ADMIN
            {
                path: 'products/new',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/products/product-form/product-form')
                        .then(m => m.ProductForm)
            },

            // Editar producto: ADMIN
            {
                path: 'products/:idProduct/edit',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/products/product-form/product-form')
                        .then(m => m.ProductForm)
            },

            // ==========================================
            // INVENTARIO
            // ==========================================

            // Consultar y gestionar movimientos: ADMIN
            {
                path: 'inventory',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/inventory/inventory-list/inventory-list')
                        .then(m => m.InventoryList)
            },

            // Listar usuarios
            {
                path: 'users',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/users/user-list/user-list')
                        .then(m => m.UserList)
            },

            // Registrar usuario
            {
                path: 'users/new',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/users/user-form/user-form')
                        .then(m => m.UserForm)
            },

            // Editar usuario
            {
                path: 'users/:idUser/edit',
                canActivate: [roleGuard],
                data: { roles: ['ADMIN'] },
                loadComponent: () =>
                    import('./page/users/user-form/user-form')
                        .then(m => m.UserForm)
            },

            // Cambiar contraseña
            {
                path: 'password',
                loadComponent: () =>
                    import('./page/users/user-password/user-password')
                        .then(m => m.UserPassword)
            }

        ]
    },

    // ==========================================
    // RUTA INICIAL
    // ==========================================

    {
        path: '',
        pathMatch: 'full',
        redirectTo: 'login'
    },

    // ==========================================
    // RUTA NO ENCONTRADA
    // ==========================================

    {
        path: '**',
        redirectTo: 'login'
    }

];