import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { MainSidebar } from '../main-sidebar/main-sidebar';
import { MainTopbar } from '../main-topbar/main-topbar';

import { AuthService } from '../../security/auth.service';

@Component({
    selector: 'app-main-layout',
    standalone: true,
    imports: [
        RouterOutlet,
        MainSidebar,
        MainTopbar
    ],
    templateUrl: './main-layout.html',
    styleUrl: './main-layout.css'
})
export class MainLayout {

    private readonly authService = inject(AuthService);

    readonly mobileNavVisible = signal(false);

    toggleNav(): void {
        this.mobileNavVisible.update(open => !open);
    }

    closeMobileNav(): void {
        this.mobileNavVisible.set(false);
    }

    logout(): void {
        this.closeMobileNav();
        void this.authService.logout();
    }
}