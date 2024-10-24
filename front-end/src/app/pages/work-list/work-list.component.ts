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
  statusFilter = ''
  dropdownOpenStates: { [key: string]: boolean } = {};
  isLoading = true
  showConfirmDeleteDialog = false

  constructor(private apiService: ApiService, private router: Router) {}
  ngOnInit(): void {
    this.apiService.getWorks(this.token, this.page, this.size).subscribe({
      next: (res: any) => {
        console.log(res)
        this.works = res?.data?.content;
        this.totalItems = res?.data?.totalElements
        this.works.map(work => {
          this.apiService.getProjectDetail(this.token, work.projectId).subscribe({
            next: (res: any) => {
              work.projectName = res?.result?.projectName || 'Chưa có dự án'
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

  fetchPerformer(performerId: string) {
    this.apiService.getProfileByUserId(performerId).subscribe((res: any) => {
      this.works.map(work => {
        if (work.performerId === performerId) {
          work.performer = res
        }
      })
    })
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
