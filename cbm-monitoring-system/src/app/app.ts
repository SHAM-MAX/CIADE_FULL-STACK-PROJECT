import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet
} from '@angular/router';
import { filter } from 'rxjs/operators';
import { AppRole } from './services/api.models';
import { AuthService } from './services/auth.service';
import { UserService } from './services/user';

interface NavItem {
  label: string;
  path: string;
  icon: string;
  roles: AppRole[];
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class App implements OnInit {
  showSidebar = false;
  user: { name: string; role: AppRole } | null = null;
  showNotifications = false;

  readonly navItems: NavItem[] = [
    { label: 'Dashboard', path: '/dashboard', icon: 'bi-grid-fill', roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    { label: 'Upload Sensor Data', path: '/upload-data', icon: 'bi-cloud-upload', roles: ['SUPER_ADMIN', 'ADMIN'] },
    { label: 'Employee Management', path: '/employee-status', icon: 'bi-people', roles: ['SUPER_ADMIN', 'ADMIN'] },
    { label: 'Industry Data', path: '/industry-data', icon: 'bi-graph-up', roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    { label: 'Testing Analysis', path: '/testing-analysis', icon: 'bi-flask', roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER', 'OPERATOR', 'CUSTOMER_USER'] },
    { label: 'Reports', path: '/reports', icon: 'bi-file-text', roles: ['SUPER_ADMIN', 'ADMIN', 'ENGINEER'] },
    { label: 'Audit Logs', path: '/audit-logs', icon: 'bi-shield-check', roles: ['SUPER_ADMIN', 'ADMIN'] }
  ];

  notifications: { title: string; time: string; type: string; icon: string }[] = [];

  constructor(
    private router: Router,
    private userService: UserService,
    private auth: AuthService
  ) {
    this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe((event) => {
        const authRoutes = ['/login', '/forgot-password', '/verify-otp', '/reset-password'];
        this.showSidebar = !authRoutes.some((path) => event.urlAfterRedirects.startsWith(path));
      });
  }

  ngOnInit() {
    const name = this.auth.username;
    const role = this.auth.role;

    if (name && role) {
      this.userService.setUser({ name, role });
    }

    this.userService.currentUser.subscribe((user) => {
      this.user = user;
    });
  }

  canShow(item: NavItem): boolean {
    return !!this.user?.role && item.roles.includes(this.user.role);
  }

  toggleNotifications() {
    this.showNotifications = !this.showNotifications;
  }

  clearNotifications() {
    this.notifications = [];
    this.showNotifications = false;
  }

  logout() {
    this.auth.clearSession();
    this.userService.clearUser();
    this.router.navigate(['/login']);
  }

  openSettings() {
    this.router.navigate(['/settings']);
  }

  viewAllNotifications() {
    this.router.navigate(['/audit-logs']);
    this.showNotifications = false;
  }
}
