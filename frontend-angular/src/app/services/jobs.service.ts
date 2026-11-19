
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth';

export interface Company {
  id: number;
  name: string;
  industry: string;
  website: string;
  location: string;
  description: string;
}

export interface Job {
  id: number;
  companyId: number;
  companyName: string;
  title: string;
  employmentType: string;
  location: string;
  status: string;
  description: string;
  requirements: string;
  deadline: string;
  createdAt: string;
}

export interface JobRequest {
  companyId: number;
  title: string;
  employmentType: string;
  location: string;
  description: string;
  requirements: string;
  deadline: string | null;
  status: string;
}

@Injectable({
  providedIn: 'root'
})
export class JobsService {
  private readonly apiUrl = 'http://localhost:8080/api';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  getJobs(): Observable<Job[]> {
    return this.http.get<Job[]>(
      `${this.apiUrl}/jobs`,
      { headers: this.getHeaders() }
    );
  }

  getCompanies(): Observable<Company[]> {
    return this.http.get<Company[]>(
      `${this.apiUrl}/companies`,
      { headers: this.getHeaders() }
    );
  }

  createJob(data: JobRequest): Observable<Job> {
    return this.http.post<Job>(
      `${this.apiUrl}/jobs`,
      data,
      { headers: this.getHeaders() }
    );
  }

  updateJob(id: number, data: JobRequest): Observable<Job> {
    return this.http.put<Job>(
      `${this.apiUrl}/jobs/${id}`,
      data,
      { headers: this.getHeaders() }
    );
  }

  deleteJob(id: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(
      `${this.apiUrl}/jobs/${id}`,
      { headers: this.getHeaders() }
    );
  }
}