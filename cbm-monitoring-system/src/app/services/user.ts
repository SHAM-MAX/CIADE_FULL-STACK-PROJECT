import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { AppRole } from './api.models';

export interface AppUser {
  name: string;
  role: AppRole;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private userSubject = new BehaviorSubject<AppUser | null>(null);

  // 🔁 Observable for components
  currentUser = this.userSubject.asObservable();

  // ✅ SET USER (LOGIN / RESTORE)
  setUser(user: AppUser) {
    this.userSubject.next(user);
  }

  // ❌ CLEAR USER (LOGOUT)
  clearUser() {
    this.userSubject.next(null);
  }

  // 🧠 SYNC ACCESS (optional but useful)
  getCurrentUser(): AppUser | null {
    return this.userSubject.value;
  }
}
