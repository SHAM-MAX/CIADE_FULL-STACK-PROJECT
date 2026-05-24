import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router } from '@angular/router';
import { AppRole } from '../services/api.models';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {

    constructor(private router: Router) { }

    canActivate(route: ActivatedRouteSnapshot): boolean {
        const allowedRoles = route.data['roles'] as AppRole[];
        const role = localStorage.getItem('role');

        if (!role || !allowedRoles.includes(role as AppRole)) {
            this.router.navigate(['/login']);
            return false;
        }

        return true;
    }
}
