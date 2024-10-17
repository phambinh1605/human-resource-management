import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {DropdownModule} from 'primeng/dropdown';
import {CalendarModule} from 'primeng/calendar';
import { ApiService } from '../../services/api/api.service';
import { Project } from '../../models/project.model';
import { CommonModule, DatePipe } from '@angular/common';
import { Profile } from '../../models/profile.model';
import { MessageService } from 'primeng/api';
import { Router } from '@angular/router';
import { Location } from '@angular/common';
import { ModalComponent } from '../../components/modal/modal.component';
import { animate, style, transition, trigger } from '@angular/animations';
import { ButtonComponent } from '../../components/button/button.component';
import { SearchBarComponent } from '../../components/search-bar/search-bar.component';
import { MultiSelectModule } from 'primeng/multiselect';
@Component({
  selector: 'app-add-project',
  standalone: true,
  imports: [
    DropdownModule,
    CalendarModule,
    FormsModule,
    DatePipe,
    CommonModule, 
    ModalComponent,
    ButtonComponent,
    SearchBarComponent,
    MultiSelectModule
  ],
  providers: [DatePipe, MessageService],
  templateUrl: './add-project.component.html',
  styleUrl: './add-project.component.scss',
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

export class AddProjectComponent implements OnInit{
 
  startDate: Date = new Date();
  project = {} as Project;
  status: string = 'ONLINE';
  pmData: Profile[] = [];
  pmOptions: { label: string; value: string }[] = [];
  selectedPmIds: string[] = [];
  statusOptions: { label: string; value: string }[] = [
    { label: 'Đang hoạt động', value: 'ONLINE' },
    { label: 'Ngừng hoạt động', value: 'OFFLINE' }
  ];
  isModalOpen: boolean = false;
  profiles: Profile[] = [];
  checkedProfiles: Profile[] = [];
  isSubmitted: boolean = false;

  constructor(
    private apiService: ApiService,
    private datePipe: DatePipe,
    private messageService: MessageService,
    private router: Router,
    private location: Location,
  ) {}

  token = localStorage.getItem('token') || ''

  isFormValid(): boolean {
    return !!(this.project.projectName && this.project.projectCode && this.project.pmIds);
  }

  ngOnInit(): void {
    this.project.status = this.status;
    this.fetchProfiles();
  }

  fetchProfiles(): void {
    this.apiService.getProfiles(this.token, 1, 1000).subscribe({
      next: (res: any) => {
        if (res && res.result && Array.isArray(res.result.data)) {
          this.profiles = res.result.data;
          this.pmData = res?.result?.data.filter((profile: any) => profile.roles.includes('PM'));
          this.pmOptions = this.pmData.map((profile: any) => ({ label: profile.fullName, value: profile.userId }));
        } else {
          console.error('Unexpected API response structure:', res);
        }
      },
      error: (err) => {
        console.error('Error fetching profiles:', err);
      }
    })
  }

  onFilterChange(): void {
    const token = localStorage.getItem('token')
  }


  onStatusChange(event: any): void {
    this.project.status = event.value
  }

  onPmChange(event: any): void {
    const selectedValues = event.value
    this.project.pmIds = {}
    selectedValues.forEach((pmId: string) => {
      this.project.pmIds[pmId] = {
        status: 'ACTIVE',
        time: this.datePipe.transform(new Date(), 'dd/MM/yyyy') || '',
        fullName: this.profiles.find(profile => profile.userId === pmId)?.fullName || ''
      }  
    });
    console.log(this.project.pmIds)
  }

  handleSubmit(): void {
    this.isSubmitted = true;
    if (!this.isFormValid()) {
      return;
    }
    const formattedDate = this.datePipe.transform(this.startDate, 'dd/MM/yyyy') || '';
    this.project.startDate = formattedDate;
    this.project.employeeIds = this.checkedProfiles.map(profile => profile.userId)
    console.log(this.project)
    this.apiService.addProject(this.token, this.project)
    .subscribe((res : any) => {
      this.location.back()
      this.messageService.add({
        severity: 'success',
        summary: 'Success',
        detail: 'Thêm dự án thành công'
      });
    }, (err) => {
      this.messageService.add({
        severity: 'error',
        summary: 'Error',
        detail: 'Có lỗi xảy ra, vui lòng thử lại'
      });
    })
  }

  handleCancel(): void {
    this.location.back()
  }

  selectProfile(profile: Profile): void {
  }


  showCheckedProfiles(profiles: Profile[]): void {
    this.checkedProfiles = profiles
  }

  openModal(): void {
    this.profiles = this.profiles.filter(p => !Object.keys(this.project.pmIds).includes(p.userId)) 
    this.isModalOpen = true;    
  }


  closeModal(): void {
    this.isModalOpen = false;
  }

  getEmployeeDisplay(): string {
    return this.checkedProfiles.length === 0 
      ? 'Thêm nhân viên' 
      : this.checkedProfiles.map(profile => profile.fullName).join(', ');
  }
}
