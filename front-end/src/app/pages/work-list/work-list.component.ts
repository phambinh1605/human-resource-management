import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../services/api/api.service';
import { CommonModule, DatePipe } from '@angular/common';
import { Work } from '../../models/work.model';
import { SearchBarComponent } from '../../components/search-bar/search-bar.component';
import { ButtonComponent } from '../../components/button/button.component';
import { Profile } from '../../models/profile.model';
import { Router, RouterModule } from '@angular/router';
import { NgScrollbar, NgScrollbarModule } from 'ngx-scrollbar';
import { FormsModule } from '@angular/forms';
import { DropdownModule } from 'primeng/dropdown';
import { WorkingLog } from '../../models/workingLog.model';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';
import { animate, style } from '@angular/animations';
import { transition, trigger } from '@angular/animations';
import {CONFIG} from "../../utils/api-path";
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
@Component({
  selector: 'app-work-list',
  standalone: true,
  imports: [FormsModule,CommonModule, DatePipe, SearchBarComponent,
      ButtonComponent, RouterModule, NgScrollbarModule, DropdownModule, ProgressSpinnerModule,
      ConfirmDialogComponent
    ],
  templateUrl: './work-list.component.html',
  styleUrl: './work-list.component.scss',

  animations: [
    trigger('fadeInOut', [
      transition(':enter', [
        style({ opacity: 0 }),
        animate(300, style({ opacity: 1 }))
      ]),
      transition(':leave', [
        animate(300, style({ opacity: 0 }))
      ])
    ])
  ]
})


export class WorkListComponent implements OnInit{
  token = localStorage.getItem('token') as string
  page = 0
  size = 10
  works: Work[] = []
  selectedWorks: Work[] = []
  filteredWorks: Work[] = []; // This will hold the filtered works
  statusFilter: string = 'PENDING'; 
  workIds: string[] = []
  performer: Profile = {} as Profile
  totalItems = 0
  isDropdownOpen: boolean = true;
  statusOptions = [
    { label: 'Chờ duyệt', value: 'PENDING' },
    { label: 'Đã duyệt', value: 'APPROVED' },
    { label: 'Đã từ chối', value: 'REJECTED' },
    { label: 'Bản nháp', value: 'DRAFT' }
  ];
  dropdownOpenStates: { [key: string]: boolean } = {};
  isLoading = true
  showConfirmDeleteDialog = false
  activeStyle = 'bg-blue-500 hover:bg-blue-600 text-white'
  currentUser: User | null = null;

  constructor(private apiService: ApiService, private router: Router, private userStore: UserStore) {
    this.userStore.getUser().subscribe((user) => {
      this.currentUser = user;
    });
  }

  ngOnInit(): void {
    console.log("current user", this.currentUser)

    this.apiService.getWorks(this.token, this.page, this.size).subscribe({
      next: (res: any) => {
        this.works = res?.data?.content;
        this.filterWorks(); // Call filterWorks instead of directly assigning
        this.totalItems = res?.data?.totalElements;
        console.log("works", this.works)
        this.works.map(work => {
          this.apiService.getProjectDetail(this.token, work.projectId).subscribe({
            next: (res: any) => {
              work.projectName = res?.result?.projectName || 'Chưa có dự án'
              work.pmIds = Object.keys(res?.result?.pmIds)
              console.log(this.works)
            },
            error: (error) => {
              work.projectName = 'Chưa có dự án'
            }
          })
          this.fetchPerformer(work.performerId)
        })
      },
      error: (error) => {
        console.error('Error fetching works:', error);
      },
      complete: () => {
        this.isLoading = false
      }
    })
  }


  checkAuthorize(work: Work): boolean | undefined{
    if(work.pmIds.includes(this.currentUser?.userId || '')) {
      return true
    }
    return false
    // return this.currentUser?.roles?.includes('ADMIN') || this.currentUser?.roles?.includes('HR') || this.currentUser?.roles?.includes('ACCOUNTANT')
  }

  fetchPerformer(performerId: string) {
    this.apiService.getProfileByUserId(performerId).subscribe((res: any) => {
      this.works.map(work => {
        if (work.performerId === performerId) {
          work.performer = res
        }
      })
    })
  }
  
  setStatusFilter(status: string) {
    this.statusFilter = status;
    this.filterWorks()
  }

  toggleSelection(work: Work) {
    if (this.selectedWorks.includes(work)) {
      this.selectedWorks = this.selectedWorks.filter(w => w !== work);
    } else {
      this.selectedWorks.push(work);
    }
    this.workIds = this.selectedWorks.map(work => work.id)
    console.log(this.selectedWorks)
  }

  toggleDropdown(workId: string) {
    this.dropdownOpenStates[workId] = !this.dropdownOpenStates[workId];
    console.log(workId)
  }

  changeStatus(status: string) {
    console.log(status)
  }

  onStatusFilterChange(status: string) {
    this.statusFilter = status;
    this.filterWorks();
  }
  
  filterWorks() {
    if (this.statusFilter) {
      this.filteredWorks = this.works.filter((work: Work) => work.status === this.statusFilter);
    } else {
      this.filteredWorks = [...this.works];
    }
    this.totalItems = this.filteredWorks.length;
    // If you're using pagination, you might want to reset to the first page here
    this.page = 0;
  }

  workHoursFormat(workHours: number): string {
    if (workHours === Math.floor(workHours)) {
      return `${Math.floor(workHours)} giờ`;
    } else {
      return `${Math.floor(workHours)} giờ ${Math.round((workHours - Math.floor(workHours)) * 60)} phút`;
    }
  }
  getWorkCountByStatus(status: string): number {
    return this.works.filter(work => work.status === status).length;
  }

  approveWorks() {
    let workingLog: WorkingLog = {} as WorkingLog; // Initialize the array
    this.selectedWorks.forEach(w => {
       workingLog = {
         statusOld: w.status,
         statusNew: 'APPROVED',
         descriptionOld: w.description,
         descriptionNew: w.description,
         note: 'Work approved!',
         id: w.id,
         objectId: w.id,
         objectName: w.projectName,
         workHourOld: w.workHours.toString(),
         workHourNew: w.workHours.toString()
       }
       w.workingLog = workingLog
       w.status = 'APPROVED'
    });
    console.log(this.selectedWorks)
    this.apiService.updateWorks(this.token, this.selectedWorks).subscribe({
      next: (res: any) => {
        this.selectedWorks = []
        console.log(res)
        this.ngOnInit()
      },
      error: (error) => {
        console.error('Error approving works:', error);
      }
    })
  }



  handleShowConfirmDeleteDialog() {
    this.showConfirmDeleteDialog = true
  }
  deleteWorks() {
    this.apiService.deleteWorks(this.token, this.workIds).subscribe({
      next: (res: any) => {
        this.selectedWorks = []
        this.showConfirmDeleteDialog = false
        this.ngOnInit()
      },
      error: (error) => {
        console.error('Error deleting works:', error);
      }
    })
  }
  cancelDelete() {
    this.showConfirmDeleteDialog = false
  }

  navigateToViewDetail(work: Work) {
    this.router.navigate(['/work/'+work.id]);
    }

  moveToAddWork() {
    this.router.navigate(['/add-work']);
  }

  protected readonly CONFIG = CONFIG;
}
