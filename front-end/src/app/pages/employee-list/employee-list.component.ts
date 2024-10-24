import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { TableModule } from 'primeng/table';
import { ApiService } from '../../services/api/api.service';
import { Profile } from '../../models/profile.model';
import { CommonModule } from '@angular/common';
import { PaginatorModule } from 'primeng/paginator';
import { SearchBarComponent } from "../../components/search-bar/search-bar.component";
import { ButtonComponent } from "../../components/button/button.component";
import { PaginatorComponent } from "../../components/paginator/paginator.component";
import { Router, RouterLink } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { InputTextModule } from 'primeng/inputtext';
import { DropdownModule } from 'primeng/dropdown';
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
import { convertRole } from '../../utils/converter';
import { Department } from '../../models/department.model';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';
import { animate, style, transition, trigger } from '@angular/animations';
import { NgScrollbarModule } from 'ngx-scrollbar';
import {CONFIG} from "../../utils/api-path";
@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [TableModule, CommonModule, PaginatorModule,
     SearchBarComponent, ButtonComponent, PaginatorComponent,
     RouterLink, ToastModule, DropdownModule, InputTextModule, ConfirmDialogComponent, NgScrollbarModule],

  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.scss',
  providers: [MessageService, DropdownModule, InputTextModule, ConfirmDialogComponent],
  animations: [
    trigger('fadeInOut', [
      transition(':enter', [
        style({ opacity: 0, transform: 'translateY(100%)' }),
        animate('200ms', style({ opacity: 1, transform: 'translateY(0)' }))
      ]),
      transition(':leave', [
        animate('200ms', style({ opacity: 0, transform: 'translateY(100%)' }))
      ])
    ])
  ]
})

export class EmployeeListComponent implements OnInit {
  statusOptions: { label: string; value: string }[] = [
    { label: 'Đang hoạt động', value: 'ONLINE' },
    { label: 'Ngừng hoạt động', value: 'OFFLINE' }
  ];
  roleOptions: { label: string; value: string }[] = [
    { label: 'Admin', value: 'ADMIN' },
    { label: 'Nhân sự', value: 'HR' },
    { label: 'Quản lý dự án', value: 'PM' },
    { label: 'Ban giám đốc', value: 'DIRECTOR' },
    { label: 'Kế toán', value: 'ACCOUNTANT' },
    { label: 'Nhân viên', value: 'EMPLOYEE' }
  ]

  user : User = {} as User
  profiles : Profile[] = []
  paginatedProfiles: Profile[] = [];
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  departments: Department[] = [];
  showConfirmDeleteDialog = false;
  showConfirmChangeStatusDialog = false;
  profileToDelete: Profile | null = null;
  profileToChangeStatus: Profile | null = null;
  changedStatus: string = '';
  selectedStatus: string = '';
  selectedRole: string = '';
  searchTerm: string = '';
  token: string = localStorage.getItem('token') || '';
  userChangedStatus: User = {} as User

  constructor(private apiService: ApiService,
     private http: HttpClient,
     private messageService: MessageService,
     private router: Router,
     private userStore: UserStore
     ) {
      this.userStore.getUser().subscribe((user) => {
        if (user) {
          this.user = user;
        }
      });
     }

     ngOnInit(): void {
      if (this.token) {
        // this.fetchDepartment().subscribe({
        //   next: () => {
            this.onFilterChange()
        //   },
        //   error: (error) => {
        //     console.error('Error fetching departments:', error);
        //   }
        // });
      } else {
        console.error("No token found!");
      }
    }

  // fetchDepartment(): Observable<any> {
  //   return this.apiService.getDepartments(this.token).pipe(
  //     tap((res: any) => {
  //       this.departments = res?.data;
  //     })
  //   );
  // }
  getDepartmentNames(profile: any): string {
    return profile.departments?.map((d: any) => d.departmentName).join(', ') || 'N/A';
  }

  onFilterChange(): void {
    const token = localStorage.getItem('token')
    if(token) {
      this.apiService.filterProfiles(token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).subscribe({
        next: (res: any) => {
          this.totalItems = res?.totalElements;
          this.totalPages = res?.totalPages;
          this.profiles = res.content.map((p: Profile) => {
            return {
              ...p,
              roles: p.roles.map((role: string) => convertRole(role)),
              // departments: this.departments.find(d => d.id === p.department)?.departmentName || 'N/A'
            }
          })
          console.log(this.profiles)
        },
        error: (error) => {
          console.error('Error filtering profiles:', error);
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Có lỗi xảy ra, vui lòng thử lại'
          });
        }
      });
    } else {
      console.error("No token found!");
    }
  }


  onSearchChange(searchValue: string): void {
    this.searchTerm = searchValue;
    this.onFilterChange()
  }

  onPageChange(event: any): void {
    this.currentPage = event.page + 1;
    this.itemsPerPage = event.rows;
    this.onFilterChange()
  }

  navigateToAddUser(): void {
    this.router.navigate(['/add-user'])
  }

  viewProfile(userId: string): void {
    this.router.navigate(['/profile', userId])
  }

  editProfile(profile: any): void {
    this.router.navigate(['/profile/edit', profile.userId])
  }


  openConfirmDialog(profile: any, status: string) {
    this.showConfirmChangeStatusDialog = true;
    this.profileToChangeStatus = profile;
    this.changedStatus = status
  }

  confirmChangeStatus(event: { status: string , profile: Profile | null }) {
    this.showConfirmChangeStatusDialog = false;
    if (event.profile) {
      this.handleChangeStatus(event.profile, event.status)
    }
  }

  handleChangeStatus(profile: Profile, status: string): void {
    this.userChangedStatus.userStatus = status
    this.apiService.changeCredentials(this.token, profile.userId, this.userChangedStatus).subscribe({
      next: (res: any) => {
        this.onFilterChange()
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: `Cập nhật trạng thái thành công`
        });
      }
    })
  }


  changeStatus(profile : Profile, status: string): void {
    this.showConfirmChangeStatusDialog = true;
  }

  cancelChangeStatus(): void {
    this.showConfirmChangeStatusDialog = false;
  }

  confirmDelete(profile: any): void {
    this.showConfirmDeleteDialog = true;
    this.profileToDelete = profile;
  }

  cancelDelete(): void {
    this.showConfirmDeleteDialog = false;
    this.profileToDelete = null;
  }

  deleteProfile(): void {
    if (this.profileToDelete) {
      const token = localStorage.getItem('token');
      if (!token) {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Authentication error. Please log in again.'
        });
        return;
      }

      const headers = new HttpHeaders({
        'Authorization': `Bearer ${token}`
      });
      const deleteUrl = CONFIG.GATEWAY + `/identity/delete/${this.profileToDelete.userId}`;
      this.http.delete(deleteUrl, { headers }).subscribe(
        () => {
          this.profiles = this.profiles.filter(p => p.username !== this.profileToDelete?.username);
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: `Xóa nhân viên ${this.profileToDelete?.fullName} thành công`
          });
          this.onFilterChange()
          this.showConfirmDeleteDialog = false;
          this.profileToDelete = null;
        },
        (error) => {
          console.error('Error deleting profile:', error);
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Có lỗi xảy ra, vui lòng thử lại'
          });
        }
      );
    }
  }

  protected readonly CONFIG = CONFIG;
}
