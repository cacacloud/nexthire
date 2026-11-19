
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth';
import { Company } from './jobs.service';

export interface CompanyRequest {
  name: string;
  industry: string;
  website: string;
  location: string;
  description: string;
}

@Injectable({
  providedIn: 'root'
})
export class CompaniesService {
  private readonly apiUrl = 'http://localhost:8080/api/companies';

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

  getCompanies(): Observable<Company[]> {
    return this.http.get<Company[]>(
      this.apiUrl,
      { headers: this.getHeaders() }
    );
  }

  createCompany(data: CompanyRequest): Observable<Company> {
    return this.http.post<Company>(
      this.apiUrl,
      data,
      { headers: this.getHeaders() }
    );
  }

  updateCompany(
    id: number,
    data: CompanyRequest
  ): Observable<Company> {
    return this.http.put<Company>(
      `${this.apiUrl}/${id}`,
      data,
      { headers: this.getHeaders() }
    );
  }

  deleteCompany(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`,
      { headers: this.getHeaders() }
    );
  }
}
