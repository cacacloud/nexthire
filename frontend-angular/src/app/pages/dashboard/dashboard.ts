
import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth';

interface DashboardResponse {
  totalJobs: number;
  activeJobs: number;
  totalApplications: number;
  inReview: number;
  accepted: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  userName = 'Administrator';

  totalJobs = 0;
  activeJobs = 0;
  totalApplications = 0;
  inReview = 0;
  accepted = 0;

  isLoading = true;
  errorMessage = '';

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getUser();

    if (user?.name) {
      this.userName = user.name;
    }

    this.loadDashboard();
  }

  loadDashboard(): void {
    const token = this.authService.getToken();

    if (!token) {
      this.router.navigate(['/']);
      return;
    }

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    this.isLoading = true;
    this.errorMessage = '';

    this.http.get<DashboardResponse>(
      'http://localhost:8080/api/dashboard/summary',
      { headers }
    ).subscribe({
      next: (response) => {
        this.totalJobs = response.totalJobs ?? 0;
        this.activeJobs = response.activeJobs ?? 0;
        this.totalApplications = response.totalApplications ?? 0;
        this.inReview = response.inReview ?? 0;
        this.accepted = response.accepted ?? 0;

        this.isLoading = false;
      },
      error: (error) => {
        console.error('Gagal mengambil data dashboard:', error);

        this.errorMessage =
          'Gagal mengambil data dashboard. Silakan coba lagi.';

        this.isLoading = false;
      }
    });
  }
}
