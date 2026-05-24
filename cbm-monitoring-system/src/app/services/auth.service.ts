import { Injectable } from '@angular/core';
import { AppRole, LoginResponse } from './api.models';

@Injectable({ providedIn: 'root' })
export class AuthService {

    setSession(token: string, role: AppRole, name: string) {
        localStorage.setItem('token', token);
        localStorage.setItem('role', role);
        localStorage.setItem('email', name);
    }

    setLoginSession(response: LoginResponse, email: string) {
        const primaryRole = response.roles?.[0];
        if (!response.accessToken || !primaryRole) {
            throw new Error('Invalid server response');
        }

        this.setSession(response.accessToken, primaryRole, email);
        if (response.companyId !== undefined) {
            localStorage.setItem('companyId', String(response.companyId));
        }
        if (response.companyName) {
            localStorage.setItem('companyName', response.companyName);
        }
    }

    clearSession() {
        localStorage.clear();
    }

    get role(): AppRole | '' {
        const role = localStorage.getItem('role');
        return role === 'SUPER_ADMIN' || role === 'ADMIN' || role === 'ENGINEER' || role === 'OPERATOR' || role === 'CUSTOMER_USER' ? role : '';
    }

    get username(): string {
        return localStorage.getItem('email') || '';
    }

    get isAdmin(): boolean {
        return this.role === 'SUPER_ADMIN' || this.role === 'ADMIN';
    }

    get isUser(): boolean {
        return this.role === 'ENGINEER' || this.role === 'OPERATOR' || this.role === 'CUSTOMER_USER';
    }

    get isLoggedIn(): boolean {
        return !!localStorage.getItem('token');
    }
}
