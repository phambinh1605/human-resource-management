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
import { forkJoin, map, Observable } from 'rxjs';
import { AddProjectComponent } from "../add-project/add-project.component";
import { animate, style, transition, trigger } from '@angular/animations';
import { convertRole } from '../../utils/converter';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-project-list',
  standalone: true,
  imports: [TableModule, CommonModule, PaginatorModule,
    SearchBarComponent, ButtonComponent, PaginatorComponent,
    RouterLink, ToastModule, DropdownModule, InputTextModule,
    AddProjectComponent, ConfirmDialogComponent,
    SearchBarComponent
  ],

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
  managerNames : string [] = []
  employeeNames: string [] = []
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  showConfirmDialog = false;
  projectToDelete: Project | null = null;
  isLoading = false;
  statusOptions: { label: string; value: string }[] = [
    { label: 'Đang hoạt động', value: 'ONLINE' },
    { label: 'Ngừng hoạt động', value: 'OFFLINE' }
  ];
  selectedStatus: string = '';

  isTooltipVisible = false
  hoveredProjectId: string | null = null;
  searchTerm: string = ''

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
    this.onFilterChange()
  }

  
  onFilterChange(): void {
    const token = localStorage.getItem('token')
    if(token) {
      this.apiService.filterProjects(token,0,this.itemsPerPage,this.selectedStatus,this.searchTerm).subscribe({
        next: (res: any) => {
          this.projects = res?.content;
          this.totalItems = res?.totalElements;
          this.totalPages = res?.totalPages;
          this.projects = this.projects.map((p) => {
            this.fetchEmployees(p.employeeIds)
            return{
              ...p,
              employeeNames: []
            }
          })
          this.projects.forEach((project, index) => {
            this.fetchManagers(Object.keys(project.pmIds).filter(id => project.pmIds[id].status === 'ACTIVE')).subscribe(names =>{
              this.projects[index].managerNames = names
            })
            this.fetchEmployees(project.employeeIds).subscribe(names =>{
              this.projects[index].employeeNames = names
            })
            console.log(this.projects)
          })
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
    console.log(this.selectedStatus)
    console.log(this.itemsPerPage)
    console.log(this.currentPage -1 )
  }

  fetchProjects(): void {
    const token = localStorage.getItem('token');
    if (token) {
      this.apiService.getProjects(token, this.currentPage, this.itemsPerPage).subscribe({
        next: (res: any) => {
          if (res?.result?.data) {
            this.projects = res.result.data;
            this.totalItems = res.result.totalElements;
            this.totalPages = res.result.totalPages;
           
            this.projects = this.projects.map((p) => {
              const employeeNames$ = this.fetchEmployees(p.employeeIds)
              return{
                ...p,
                employeeNames: []
              }
            })
            this.projects.forEach((project, index) => {
              // this.managerNames[project.pmIds] = this.getManagerName(project.pmId) 
              this.fetchEmployees(project.employeeIds).subscribe(names =>{
                this.projects[index].employeeNames = names
              })
              console.log(this.projects)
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
    console.log(this.selectedStatus)
  }

  fetchEmployees(employeeIds: string[]): Observable<string[]> {
    const employeeObservables = employeeIds.map(id => 
      this.apiService.getProfileByUserId(id).pipe(
        map((res: any) => res.fullName)
      )
    );
  
    return forkJoin(employeeObservables);
  }

  fetchManagers(pmIds: string[]): Observable<string[]> {
    const manageObservables = pmIds.map(id => 
      this.apiService.getProfileByUserId(id).pipe(
        map((res: any) => res.fullName)
      )
    );
    return forkJoin(manageObservables);
  }


  navigateToProjectDetail(projectId: string): void {
    this.router.navigate([`/project/${projectId}`])
  }


  onSearchChange(searchValue: string): void {
    this.searchTerm = searchValue;
    console.log(searchValue)
    this.onFilterChange()
  } 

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

  navigateToEditProject(projectId: string): void {
    this.router.navigate(['/project/edit', projectId])
  }

  viewProfile(userId: string): void {
    this.router.navigate(['/profile', userId])
  }

  editProfile(profile: any): void {
    this.router.navigate(['/profile/edit', profile.userId])
  }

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
}
