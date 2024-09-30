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

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [TableModule, CommonModule, PaginatorModule,
     SearchBarComponent, ButtonComponent, PaginatorComponent, 
     RouterLink, ToastModule, DropdownModule, InputTextModule],

  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.scss',
  providers: [MessageService, DropdownModule, InputTextModule]
})

export class EmployeeListComponent implements OnInit {
  user : User = {} as User
  profiles : Profile[] = []
  paginatedProfiles: Profile[] = [];
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  departments: Department[] = [];
  showConfirmDialog = false;
  profileToDelete: Profile | null = null;
  statusOptions: { label: string; value: string }[] = [
    { label: 'dad', value: 'ONLINE' },
    { label: 'OFFLINE', value: 'OFFLINE' }
  ];
  roleOptions: { label: string; value: string }[] = [
    { label: 'ADMIN', value: 'ADMIN' },
    { label: 'HR', value: 'HR' },
    { label: 'PM', value: 'PM' },
    { label: 'DIRECTOR', value: 'DIRECTOR' },
    { label: 'ACCOUNTANT', value: 'ACCOUNTANT' },
    { label: 'EMPLOYEE', value: 'EMPLOYEE' }
  ]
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
        // Fetch departments first
        this.fetchDepartment().subscribe({
          next: () => {
            // Once departments are fetched, fetch profiles
            this.fetchProfiles().subscribe()
          },
          error: (error) => {
            console.error('Error fetching departments:', error);
          }
        });
      } else {
        console.error("No token found!");
      }
    }

  fetchDepartment(): Observable<any> {
    return this.apiService.getDepartments(this.token).pipe(
      tap((res: any) => {
        this.departments = res?.data;
        console.log(this.departments.map(d => d.id));
      })
    );
  }

  fetchProfiles(): Observable<any> {
    return this.apiService.getProfiles(this.token, this.currentPage, this.itemsPerPage).pipe(
      tap((res: any) => {
        if (!res || !res.result || !res.result.data) {
          console.error('Unexpected API response structure:', res);
          return;
        }
        this.profiles = res.result.data.map((p: Profile) => {
                    return {
                      ...p,
                      roles: p.roles.map((role: string) => convertRole(role)),
                      department: this.departments.find(d => d.id === p.department)?.departmentName || 'N/A'
                    }
                  });
        this.totalItems = res?.result?.totalElements;
        this.totalPages = res?.result?.totalPages;
        console.log(this.profiles);
      })
    );
  }
  onFilterChange(): void {
    const token = localStorage.getItem('token')
    if(token) {
      this.apiService.filterProfiles(token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).subscribe({
        next: (res: any) => {
          this.profiles = res?.content;
          this.totalItems = res?.totalElements;
          this.totalPages = res?.totalPages;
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

  changeStatus(profile: any, status: string): void {
    this.userChangedStatus.userStatus = status
    console.log(this.userChangedStatus) 
    this.apiService.changeCredentials(this.token, profile.userId, this.userChangedStatus).subscribe({
      next: (res: any) => {
        console.log(res)
        this.onFilterChange()
        this.messageService.add({
          severity: 'success',
          summary: 'Success',
          detail: `Cập nhật trạng thái thành công`
        });
      }
    })
    // const formData = new FormData();
    // formData.append('request', new Blob([JSON.stringify({status: status})], {type: 'application/json'}));
    // const token = localStorage.getItem('token');
    // if (token) {
    //   this.apiService.editProfile(formData, profile.userId).subscribe({
    //     next: (res: any) => {
    //       this.onFilterChange()
    //       this.messageService.add({
    //         severity: 'success',
    //         summary: 'Success',
    //         detail: `Cập nhật trạng thái thành công`
    //       });
    //     },
    //     error: (error) => {
    //       console.error('Error changing status:', error);
    //       this.messageService.add({
    //         severity: 'error',
    //         summary: 'Error',
    //         detail: 'Có lỗi xảy ra, vui lòng thử lại'
    //       });
    //     }
    //   });
    // } else {
    //   console.error("No token found!");
    // }
  }

  confirmDelete(profile: any): void {
    this.showConfirmDialog = true;
    this.profileToDelete = profile;
  }

  cancelDelete(): void {
    this.showConfirmDialog = false;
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

      const deleteUrl = `http://localhost:4040/api/v1/identity/delete/${this.profileToDelete.userId}`;
      this.http.delete(deleteUrl, { headers }).subscribe(
        () => {
          this.profiles = this.profiles.filter(p => p.username !== this.profileToDelete?.username);
          // this.updatePaginatedProfiles();
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: `Xóa nhân viên ${this.profileToDelete?.fullName} thành công`
          });
          this.showConfirmDialog = false;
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
}
