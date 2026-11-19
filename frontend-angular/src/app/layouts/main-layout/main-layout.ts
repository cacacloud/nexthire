
import { Component, OnInit } from '@angular/core';
import {
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet
} from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css'
})
export class MainLayout implements OnInit {
  userName = 'Administrator';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/']);
      return;
    }

    const user = this.authService.getUser();
    this.userName = user?.name || 'Administrator';
  }

  get pageTitle(): string {
    const path = this.router.url.split('?')[0];

    if (path.startsWith('/dashboard')) return 'Dashboard';
    if (path.startsWith('/companies')) return 'Companies';
    if (path.startsWith('/jobs')) return 'Jobs';
    if (path.startsWith('/candidates')) return 'Candidates';
    if (path.startsWith('/applications')) return 'Applications';
    if (path.startsWith('/interviews')) return 'Interviews';

    return 'Recruitment';
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
