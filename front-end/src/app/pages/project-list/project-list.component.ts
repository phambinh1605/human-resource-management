import { Component } from '@angular/core';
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
import { TableModule } from 'primeng/table';
import { OnInit } from '@angular/core';
import { Profile } from '../../models/profile.model';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ApiService } from '../../services/api/api.service';
import { Project } from '../../models/project.model';
import { map, Observable } from 'rxjs';
import { ModalComponent } from '../../components/modal/modal.component';
import { AddProjectComponent } from "../add-project/add-project.component";
import { animate, style, transition, trigger } from '@angular/animations';
import { convertRole } from '../../utils/converter';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-project-list',
  standalone: true,
  imports: [TableModule, CommonModule, PaginatorModule,
    SearchBarComponent, ButtonComponent, PaginatorComponent,
    RouterLink, ToastModule, DropdownModule, InputTextModule, ModalComponent, AddProjectComponent, ConfirmDialogComponent],

  templateUrl: './project-list.component.html',
  styleUrl: './project-list.component.scss',
  providers: [MessageService, DropdownModule, InputTextModule],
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

export class ProjectListComponent implements OnInit{
  user : User = {} as User
  projects : Project[] = []
  employees : Profile[] = []
  managerNames : {[key: string] : Observable<string>} = {}
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  showConfirmDialog = false;
  projectToDelete: Project | null = null;
  isLoading = false;
  statusOptions: { label: string; value: string }[] = [
    { label: 'ONLINE', value: 'ONLINE' },
    { label: 'OFFLINE', value: 'OFFLINE' }
  ];
  isModalOpen = false;
  // roleOptions: { label: string; value: string }[] = [
  //   { label: 'ADMIN', value: 'ADMIN' },
  //   { label: 'HR', value: 'HR' },
  //   { label: 'PM', value: 'PM' },
  //   { label: 'DIRECTOR', value: 'DIRECTOR' },
  //   { label: 'ACCOUNTANT', value: 'ACCOUNTANT' },
  //   { label: 'EMPLOYEE', value: 'EMPLOYEE' }
  // ]
  // selectedStatus: string = '';
  // selectedRole: string = '';
  // searchTerm: string = '';
  constructor(
    private apiService: ApiService,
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
    this.fetchProjects()
  }

  fetchProjects(): void {
    const token = localStorage.getItem('token');
    if (token) {
      this.apiService.getProjects(token, this.currentPage, this.itemsPerPage).subscribe({
        next: (res: any) => {
          console.log(res)
          if (res?.result?.data) {
            this.projects = res.result.data;
            this.totalItems = res.result.totalElements;
            this.totalPages = res.result.totalPages;
            this.projects.forEach(project => {
              this.managerNames[project.pmId] = this.getManagerName(project.pmId)

            })
          } else {
            console.error('Unexpected API response structure:', res);
          }
        },
        error: (error) => {
          console.error('Error fetching profiles:', error);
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

  getManagerName(userId: string): Observable<string> {
      return this.apiService.getProfileByUserId(userId).pipe(
        map((res: any) => res.fullName)
      );        
  }

  fetchEmployees(employeeIds: string[]): void {
    this.isLoading = true
    employeeIds.forEach(id => {
      this.apiService.getProfileByUserId(id).subscribe((res: any) => {
        this.employees.push(res),
        this.employees = this.employees.map(employee => ({
          ...employee,
          roles: employee.roles.map(role => convertRole(role))
        }));
        this.closeModal
      })
    })
    this.isLoading = false
  }

  viewEmployees(project: Project): void {
    this.fetchEmployees(project.employeeIds)
    this.isModalOpen = true;
  }

  navigateToProjectDetail(projectId: string): void {
    this.router.navigate([`/project/${projectId}`])
  }

  // onFilterChange(): void {
  //   const token = localStorage.getItem('token')
  //   if(token) {
  //     this.apiService.filterProfiles(token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).subscribe({
  //       next: (res: any) => {
  //         console.log(res)
  //         this.profiles = res?.content;
  //         this.totalItems = res?.totalElements;
  //         this.totalPages = res?.totalPages;
  //       },
  //       error: (error) => {
  //         console.error('Error filtering profiles:', error);
  //         this.messageService.add({
  //           severity: 'error',
  //           summary: 'Error',
  //           detail: 'Có lỗi xảy ra, vui lòng thử lại'
  //         });
  //       }
  //     });
  //   } else {
  //     console.error("No token found!");
  //   }
  // }

  // onSearchChange(searchValue: string): void {
  //   this.searchTerm = searchValue;
  //   this.onFilterChange()
  // } 

  // onPageChange(event: any): void {
  //   this.currentPage = event.page + 1;
  //   this.itemsPerPage = event.rows;
  //   console.log(event)
  //   console.log(this.currentPage, this.itemsPerPage)
  //   this.onFilterChange()
  // }

  navigateToAddProject(): void {
    this.router.navigate(['/add-project'])
  }

  viewProfile(userId: string): void {
    this.router.navigate(['/profile', userId])
  }

  editProfile(profile: any): void {
    this.router.navigate(['/profile/edit', profile.userId])
  }

  // changeStatus(profile: any, status: string): void {
  //   const formData = new FormData();
  //   formData.append('request', new Blob([JSON.stringify({status: status})], {type: 'application/json'}));
  //   const token = localStorage.getItem('token');
  //   if (token) {
  //     this.apiService.editProfile(formData, profile.userId).subscribe({
  //       next: (res: any) => {
  //         this.onFilterChange()
  //         this.messageService.add({
  //           severity: 'success',
  //           summary: 'Success',
  //           detail: `Cập nhật trạng thái thành công`
  //         });
  //       },
  //       error: (error) => {
  //         console.error('Error changing status:', error);
  //         this.messageService.add({
  //           severity: 'error',
  //           summary: 'Error',
  //           detail: 'Có lỗi xảy ra, vui lòng thử lại'
  //         });
  //       }
  //     });
  //   } else {
  //     console.error("No token found!");
  //   }
  // }

  confirmDelete(project: any): void {
    this.showConfirmDialog = true;
    this.projectToDelete = project;
  }

  cancelDelete(): void {
    this.showConfirmDialog = false;
    this.projectToDelete = null;
  }

  deleteProject(): void {
    if (this.projectToDelete) {
      const token = localStorage.getItem('token');
      if (!token) {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Authentication error. Please log in again.'
        });
        return;
      }
      this.apiService.deleteProject(token,this.projectToDelete.id).subscribe({
        next: (res: any) => {
          this.fetchProjects()
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: `Xóa dự án ${this.projectToDelete?.projectName} thành công`
          });
          this.cancelDelete();
        },
        error: (error) => {
          console.error('Error deleting project:', error);
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Có lỗi xảy ra, vui lòng thử lại'
          });
        }
      })
    }
  }  
  closeModal(): void {
    this.isModalOpen = false;
    this.employees = []
  }
}
