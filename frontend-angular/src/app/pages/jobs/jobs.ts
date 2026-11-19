
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import {
  JobsService,
  Job,
  Company,
  JobRequest
} from '../../services/jobs.service';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-jobs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './jobs.html',
  styleUrl: './jobs.css'
})
export class Jobs implements OnInit {
  jobs: Job[] = [];
  companies: Company[] = [];

  isLoading = true;
  isSaving = false;
  errorMessage = '';
  successMessage = '';

  showForm = false;
  isEditing = false;
  editingId: number | null = null;

  searchTerm = '';
  statusFilter = 'ALL';
  userName = 'Administrator';

  formData: JobRequest = this.emptyForm();

  constructor(
    private jobsService: JobsService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (!this.authService.isLoggedIn()) {
      this.router.navigate(['/']);
      return;
    }

    const user = this.authService.getUser();
    this.userName = user?.name || 'Administrator';

    this.loadCompanies();
    this.loadJobs();
  }

  get filteredJobs(): Job[] {
    const keyword = this.searchTerm.toLowerCase();

    return this.jobs.filter((job) => {
      const matchesSearch =
        (job.title || '').toLowerCase().includes(keyword) ||
        (job.companyName || '').toLowerCase().includes(keyword) ||
        (job.location || '').toLowerCase().includes(keyword);

      const matchesStatus =
        this.statusFilter === 'ALL' ||
        job.status === this.statusFilter;

      return matchesSearch && matchesStatus;
    });
  }

  get publishedCount(): number {
    return this.jobs.filter((job) => job.status === 'PUBLISHED').length;
  }

  get draftCount(): number {
    return this.jobs.filter((job) => job.status === 'DRAFT').length;
  }

  get closedCount(): number {
    return this.jobs.filter((job) => job.status === 'CLOSED').length;
  }

  emptyForm(): JobRequest {
    return {
      companyId: 0,
      title: '',
      employmentType: 'FULL_TIME',
      location: '',
      description: '',
      requirements: '',
      deadline: null,
      status: 'DRAFT'
    };
  }

  loadJobs(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.markForCheck();

    this.jobsService.getJobs().subscribe({
      next: (response) => {
        this.jobs = response || [];
        this.isLoading = false;
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Gagal mengambil data lowongan:', error);

        this.errorMessage =
          error.error?.message ||
          'Gagal mengambil data lowongan pekerjaan.';

        this.isLoading = false;
        this.cdr.markForCheck();
      }
    });
  }

  loadCompanies(): void {
    this.jobsService.getCompanies().subscribe({
      next: (response) => {
        this.companies = response || [];
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Gagal mengambil data perusahaan:', error);

        this.errorMessage =
          'Gagal mengambil daftar perusahaan. Silakan coba lagi.';

        this.cdr.markForCheck();
      }
    });
  }

  openAddForm(): void {
    if (this.companies.length === 0) {
      this.errorMessage =
        'Belum ada perusahaan. Tambahkan data perusahaan terlebih dahulu.';
      return;
    }

    this.formData = this.emptyForm();
    this.formData.companyId = this.companies[0].id;

    this.isEditing = false;
    this.editingId = null;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  openEditForm(job: Job): void {
    this.formData = {
      companyId: job.companyId,
      title: job.title,
      employmentType: job.employmentType,
      location: job.location || '',
      description: job.description || '',
      requirements: job.requirements || '',
      deadline: job.deadline || null,
      status: job.status
    };

    this.isEditing = true;
    this.editingId = job.id;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeForm(): void {
    this.showForm = false;
    this.formData = this.emptyForm();
    this.editingId = null;
    this.isEditing = false;
  }

  saveJob(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.formData.companyId) {
      this.errorMessage = 'Silakan pilih perusahaan.';
      return;
    }

    if (!this.formData.title.trim()) {
      this.errorMessage = 'Judul pekerjaan wajib diisi.';
      return;
    }

    if (!this.formData.employmentType) {
      this.errorMessage = 'Jenis pekerjaan wajib dipilih.';
      return;
    }

    this.isSaving = true;

    const wasEditing = this.isEditing;

    const payload: JobRequest = {
      ...this.formData,
      title: this.formData.title.trim(),
      deadline: this.formData.deadline || null
    };

    const request =
      wasEditing && this.editingId !== null
        ? this.jobsService.updateJob(this.editingId, payload)
        : this.jobsService.createJob(payload);

    request.subscribe({
      next: () => {
        this.isSaving = false;
        this.closeForm();

        this.successMessage = wasEditing
          ? 'Lowongan berhasil diperbarui.'
          : 'Lowongan berhasil ditambahkan.';

        this.loadJobs();
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Gagal menyimpan lowongan:', error);

        this.isSaving = false;
        this.errorMessage =
          error.error?.message ||
          'Gagal menyimpan lowongan. Periksa kembali data yang diisi.';

        this.cdr.markForCheck();
      }
    });
  }

  deleteJob(job: Job): void {
    const confirmed = window.confirm(
      `Apakah kamu yakin ingin menghapus lowongan "${job.title}"?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.jobsService.deleteJob(job.id).subscribe({
      next: () => {
        this.successMessage = 'Lowongan berhasil dihapus.';
        this.loadJobs();
        this.cdr.markForCheck();
      },
      error: (error) => {
        console.error('Gagal menghapus lowongan:', error);

        this.errorMessage =
          error.error?.message ||
          'Gagal menghapus lowongan pekerjaan.';

        this.cdr.markForCheck();
      }
    });
  }

  getStatusLabel(status: string): string {
    switch (status) {
      case 'PUBLISHED':
        return 'Published';
      case 'CLOSED':
        return 'Closed';
      default:
        return 'Draft';
    }
  }
}