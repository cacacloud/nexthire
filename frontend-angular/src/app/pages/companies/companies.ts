
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  CompaniesService,
  CompanyRequest
} from '../../services/companies.service';

import { Company } from '../../services/jobs.service';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-companies',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './companies.html',
  styleUrl: './companies.css'
})
export class Companies implements OnInit {
  companies: Company[] = [];

  isLoading = true;
  isSaving = false;
  isDeleting = false;

  showForm = false;
  isEditing = false;

  searchTerm = '';
  selectedCompanyId: number | null = null;

  errorMessage = '';
  successMessage = '';

  formData: CompanyRequest = this.emptyForm();

  constructor(
    private companiesService: CompaniesService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/']);
      return;
    }

    this.loadCompanies();
  }

  emptyForm(): CompanyRequest {
    return {
      name: '',
      industry: '',
      website: '',
      location: '',
      description: ''
    };
  }

  get filteredCompanies(): Company[] {
    const keyword = this.searchTerm.toLowerCase().trim();

    return this.companies.filter(company =>
      (company.name || '').toLowerCase().includes(keyword) ||
      (company.industry || '').toLowerCase().includes(keyword) ||
      (company.location || '').toLowerCase().includes(keyword)
    );
  }

  loadCompanies(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.markForCheck();

    this.companiesService.getCompanies().subscribe({
      next: response => {
        this.companies = response || [];
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: error => {
        console.error('Gagal mengambil data perusahaan:', error);

        this.errorMessage =
          error.error?.message ||
          'Gagal mengambil data perusahaan. Silakan coba lagi.';

        this.isLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  openForm(): void {
    this.isEditing = false;
    this.selectedCompanyId = null;
    this.formData = this.emptyForm();

    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  openEditForm(company: Company): void {
    this.isEditing = true;
    this.selectedCompanyId = company.id;

    this.formData = {
      name: company.name || '',
      industry: company.industry || '',
      website: company.website || '',
      location: company.location || '',
      description: company.description || ''
    };

    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeForm(): void {
    if (this.isSaving) {
      return;
    }

    this.showForm = false;
    this.isEditing = false;
    this.selectedCompanyId = null;
    this.formData = this.emptyForm();
  }

  saveCompany(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.formData.name.trim()) {
      this.errorMessage = 'Nama perusahaan wajib diisi.';
      return;
    }

    this.isSaving = true;

    const payload: CompanyRequest = {
      name: this.formData.name.trim(),
      industry: this.formData.industry.trim(),
      website: this.formData.website.trim(),
      location: this.formData.location.trim(),
      description: this.formData.description.trim()
    };

    const request = this.isEditing && this.selectedCompanyId !== null
      ? this.companiesService.updateCompany(
          this.selectedCompanyId,
          payload
        )
      : this.companiesService.createCompany(payload);

    request.subscribe({
      next: () => {
        this.isSaving = false;

        const message = this.isEditing
          ? 'Data perusahaan berhasil diperbarui.'
          : 'Perusahaan berhasil ditambahkan.';

        this.showForm = false;
        this.isEditing = false;
        this.selectedCompanyId = null;
        this.formData = this.emptyForm();

        this.successMessage = message;

        this.loadCompanies();
        this.cdr.markForCheck();
      },
      error: error => {
        console.error('Gagal menyimpan perusahaan:', error);

        this.isSaving = false;

        this.errorMessage =
          error.error?.message ||
          'Gagal menyimpan data perusahaan. Periksa kembali data yang diisi.';

        this.cdr.markForCheck();
      }
    });
  }

  deleteCompany(company: Company): void {
    const confirmed = window.confirm(
      `Apakah kamu yakin ingin menghapus perusahaan "${company.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.isDeleting = true;

    this.companiesService.deleteCompany(company.id).subscribe({
      next: () => {
        this.isDeleting = false;

        this.successMessage =
          `Perusahaan "${company.name}" berhasil dihapus.`;

        this.loadCompanies();
        this.cdr.markForCheck();
      },
      error: error => {
        console.error('Gagal menghapus perusahaan:', error);

        this.isDeleting = false;

        this.errorMessage =
          error.error?.message ||
          'Gagal menghapus perusahaan. Perusahaan mungkin masih memiliki lowongan pekerjaan.';

        this.cdr.markForCheck();
      }
    });
  }
}
