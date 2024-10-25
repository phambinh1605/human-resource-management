import { AfterViewInit, Component, ElementRef, OnInit, QueryList, ViewChildren } from '@angular/core';
import { Project } from '../../models/project.model';
import { ApiService } from '../../services/api/api.service';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { CommonModule, DatePipe, Location } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Profile } from '../../models/profile.model';
import { convertRole } from '../../utils/converter';
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
import { ButtonComponent } from '../../components/button/button.component';
import { DropdownModule } from 'primeng/dropdown';
import { CalendarModule } from 'primeng/calendar';
import { ModalComponent } from '../../components/modal/modal.component';
import { MessageService } from 'primeng/api';
import { animate, style, transition, trigger } from '@angular/animations';
import { Department } from '../../models/department.model';
import { NgScrollbarModule } from 'ngx-scrollbar';
import { ToastModule } from 'primeng/toast';
import {CONFIG} from "../../utils/api-path";

@Component({
  selector: 'app-project-detail',
  standalone: true,
  imports: [ CommonModule,
      RouterModule,
      ReactiveFormsModule,
      FormsModule,
      ButtonComponent,
      DropdownModule,
      CalendarModule,
      DatePipe,
      ModalComponent,
      NgScrollbarModule,
      RouterModule,
      ToastModule
    ],
  providers: [DatePipe, MessageService],
  templateUrl: './project-detail.component.html',
  styleUrl: './project-detail.component.scss',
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
export class ProjectDetailComponent implements OnInit, AfterViewInit {
  activeTab: string = 'detail';
  projectDetail: Project = {} as Project;
  projectEdit: Project = {} as Project;
  projectEmployees: Profile[] = [];
  projectManager: Profile = {} as Profile;
  pmData: Profile[] = [];
  pmOptions: { label: string; value: string }[] = [];
  pmId: string = '';
  token: string = localStorage.getItem('token') || '';
  projectId: string = '';
  user: User = {} as User
  isEditing: boolean = false;
  profiles: Profile[] = [];
  checkedProfiles: Profile[] = [];
  startDate: Date = new Date();
  isModalOpen: boolean = false;
  isModalAddPmOpen: boolean = false;
  departmentList: Department[] = [];
  submitPm: boolean = false;
  constructor(
    private apiService: ApiService,
    private route: ActivatedRoute,
    private userStore: UserStore,
    private datePipe: DatePipe,
    private messageService: MessageService,
    private router: Router,
    private location: Location

  ){
    this.userStore.getUser().subscribe((user) => {
      if (user) {
        this.user = user;
      }
    })
  }

  statusOptions: { label: string; value: string }[] = [
    { label: 'Đang hoạt động', value: 'ONLINE' },
    { label: 'Ngừng hoạt động', value: 'OFFLINE' }
  ];

  ngOnInit(): void {
    this.projectId = this.route.snapshot.params['id'];
    this.route.queryParams.subscribe(params => {
      this.activeTab = params['tab'] || 'detail';
    });
    this.getDepartmentList();
    this.fetchProjectDetail();
    this.fetchProfiles();
  }

  fetchProjectDetail(): void {
    this.apiService.getProjectDetail(this.token, this.projectId).subscribe((res: any) => {
      this.projectDetail = res.result;
      console.log(this.projectDetail)
      this.fetchEmployees(this.projectDetail.employeeIds);
      //  this.getManagerName(this.projectDetail.pmId);
      this.startDate = new Date(this.projectDetail.startDate);

    });
  }

  getDepartmentNames(profile: any): string {
    return profile.departments?.map((d: any) => d.departmentName).join(', ') || 'N/A';
  }

  getManagerName(pmId: string): void {
    this.apiService.getProfileByUserId(pmId).subscribe((res: any) => {
      this.projectManager = res;
    });
  }

  fetchEmployees(employeeIds: string[]): void {
    employeeIds.forEach(id => {
      this.apiService.getProfileByUserId(id).subscribe((res: any) => {
        res.roles = res.roles.map((role: string) => convertRole(role));
        this.projectEmployees.push(res);
        res.department = this.departmentList.find(department => department.id === res.department)?.departmentName;
        this.checkedProfiles.push(res);
      });
    })
  }

  getDepartmentList(): void {
    this.apiService.getDepartments(this.token).subscribe((res: any) => {
      this.departmentList = res.data;
    });
  }

  handleEdit(): void {
    this.fetchProfiles();
    this.isEditing = true;
  }

  fetchProfiles(): void {
    this.apiService.getProfiles(this.token, 1, 1000).subscribe({
      next: (res: any) => {
        if (res && res.result && Array.isArray(res.result.data)) {
          this.profiles = res?.result?.data;
          this.pmData = this.profiles.filter((profile: Profile) => profile.roles.includes('PM') && !this.getPmIds().includes(profile.userId));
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


  // Method to get the keys of pmIds
  getPmIds(): string[] {
    if(this.projectDetail && this.projectDetail.pmIds) {
      return Object.keys(this.projectDetail.pmIds);
    }
    return [];
  }

  handleUpdatePm(): void {
    this.submitPm = true;
    if(!this.pmId) {
      return
    }
    this.projectDetail.pmIds[this.pmId] = {
      status: 'ACTIVE',
      time: this.datePipe.transform(new Date(), 'dd/MM/yyyy') || '',
      fullName: this.pmOptions.find(option => option.value === this.pmId)?.label || ''
    };
    this.isModalAddPmOpen = false;
    this.submitPm = false;
    this.profiles.find(profile => profile.userId === this.pmId)?.roles.push('PM');
  }

  performAction(pmId: string): void {
        // Implement your action logic here
      console.log(`Action performed for PM ID: ${pmId}`);
  }

  viewProfile(userId: string): void {
    this.router.navigate(['/profile', userId]);
  }

  setActiveTab(tab: string) {
    this.activeTab = tab;
  }



  getDefaultDate(): string {
      return this.projectDetail.startDate || new Date().toISOString();
  }

  handleSave(): void {
    const formattedDate = this.datePipe.transform(this.startDate, 'dd/MM/yyyy') || '';
    this.projectEdit.startDate = formattedDate;
    this.projectEdit.description = this.projectDetail.description;
    this.projectEdit.status = this.projectDetail.status;
    this.projectEdit.projectName = this.projectDetail.projectName;
    this.projectEdit.projectCode = this.projectDetail.projectCode;
    this.projectEdit.pmIds = this.projectDetail.pmIds;
    console.log(this.projectEdit)

    this.apiService.editProject(this.token, this.projectId, this.projectEdit).subscribe({
      next: (res: any) => {
        this.projectDetail = res.result;
        this.fetchEmployees(this.projectDetail.employeeIds);
        this.messageService.add({severity:'success', summary:'Thành công', detail:'Cập nhật dự án thành công'});
        setTimeout(() => {
          this.location.back();
        }, 1000);
      },
      error: (err: any) => {
        console.error('Error fetching profiles:', err);
        this.messageService.add({severity:'error', summary:'Lỗi', detail:'Cập nhật dự án thất bại'});
      }
    });
  }

  handleCancel(): void {
    this.location.back();
  }

  showModalAddPm(): void {
    this.isModalAddPmOpen = true;
  }

  // handleDeletePm(pmId: string): void {
  //   const updatedPmIds = Object.keys(this.projectDetail.pmIds)
  //   .filter((key: string) => key !== pmId)
  //   .reduce((acc: any, key: string) => {
  //     acc[key] = this.projectDetail.pmIds[key];
  //     return acc;
  //   }, {});
  //   this.projectDetail.pmIds = updatedPmIds;
  //   console.log(this.projectDetail.pmIds)
  // }

  handleDeletePm(pmId: string): void {
    delete this.projectDetail.pmIds[pmId]; // Delete by key directly
    console.log(this.projectDetail.pmIds)
  }

  handleChangePmStatus(pmId: string, status: string): void {
    this.projectDetail.pmIds[pmId].status = status;
    console.log(this.projectDetail.pmIds)
  }

  handleAddEmployee(): void {
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.isModalAddPmOpen = false;
    this.submitPm = false;
  }

  showCheckedProfiles(profiles: Profile[]): void {
    this.checkedProfiles = profiles;
    this.projectEmployees = this.checkedProfiles;
    this.handleSaveEmployee(this.checkedProfiles)
  }

  handleSaveEmployee(employees: Profile[]): void {
    const employeeIds = employees.map(employee => employee.userId);
    this.projectEdit.employeeIds = employeeIds;
    this.apiService.editProject(this.token, this.projectId, this.projectEdit).subscribe((res: any) => {
      console.log(res)
      // this.fetchEmployees(this.projectDetail.employeeIds);
    });
  }

  //for UI tab navigation
  @ViewChildren('tabLink') tabLinks!: QueryList<ElementRef>;
  ngAfterViewInit() {
    this.updateUnderline();
  }
  getUnderlineStyles() {
    const activeIndex = this.activeTab === 'detail' ? 0 : this.activeTab === 'employees' ? 1 : this.activeTab === 'resources' ? 2 : 0;
    const tabElement = this.tabLinks?.get(activeIndex)?.nativeElement;
    if (!tabElement) return {};

    const left = tabElement.offsetLeft;
    const width = tabElement.offsetWidth;
    return { left: `${left}px`, width: `${width}px` };
  }
  private updateUnderline() {
    setTimeout(() => this.getUnderlineStyles(), 0);
  }

  protected readonly CONFIG = CONFIG;
}
