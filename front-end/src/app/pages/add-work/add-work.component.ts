import { CommonModule, DatePipe, Location } from '@angular/common';
import { Component, ElementRef, OnInit, QueryList, ViewChildren } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { DropdownModule } from 'primeng/dropdown';
import { ModalComponent } from '../../components/modal/modal.component';
import { ApiService } from '../../services/api/api.service';
import { Project } from '../../models/project.model';
import { ButtonComponent } from '../../components/button/button.component';
import { Work } from '../../models/work.model';
import { UserStore } from '../../../store';
import { Observable } from 'rxjs';
import { User } from '../../models/user.model';
import moment from 'moment-timezone';
import { Router } from '@angular/router';
import { Profile } from '../../models/profile.model';
import { NgScrollbarModule } from 'ngx-scrollbar';
import { WorkingLog } from '../../models/workingLog.model';

@Component({
  selector: 'app-add-work',
  standalone: true,
  imports: [
    CalendarModule,  
    DropdownModule,
    CalendarModule,
    FormsModule,
    DatePipe,
    CommonModule, 
    ModalComponent,
    ButtonComponent,
    NgScrollbarModule 
  ],
  templateUrl: './add-work.component.html',
  styleUrl: './add-work.component.scss'
})

export class AddWorkComponent implements OnInit{
  token = localStorage.getItem('token') || '';
    activeTab: string = 'infor';
    vietnamTimeZone = 'Asia/Ho_Chi_Minh';
    startDate = new Date();
    projects : Project[] = [];
    projectDetail : Project = {} as Project;
    projectId: string = '';
    projectOptions: { label:string, value:string} [] = [] 
    // if current user is employee
    performerId: string = '';
    performerName: string = '';

    // if current user is admin or manager,...
    performerList: Profile[] = [];
    performerNameList: string[] = [];
    performerNameOptions: { label:string, value:string} [] = [];

    pmNames: string[] = [];
    work : Work = {} as Work ;
    workType: string = '';
    workTypeOptions: { label:string, value: number } [] = [
      {label: 'Hành chính', value: 0},
      {label: 'OT', value: 1},
    ] 
    user$!: Observable<User | null>;
    currentUser: User | null = null;
    projectWorkingHistory: any[] = [];
    workingLog: WorkingLog = {} as WorkingLog;
    isSubmitted: boolean = false;


    hourOptions: {label: string, value: number}[] = Array.from({length: 13}, (_, i) => ({label: `${i} giờ`, value: i}));
    minuteOptions: {label: string, value: number}[] = Array.from({length: 4}, (_, i) => ({label: `${i * 15} phút`, value: i * 15}));
    selectedHours: number = 0;
    selectedMinutes: number = 0;

    constructor(private apiService: ApiService, private userStore: UserStore,
      private router: Router,
      private location: Location){
        this.work.status = "DRAFT",
        this.userStore.getUser().subscribe((user) => {
          this.currentUser = user;
          console.log()
        });
      }


  ngOnInit(): void {
    const roles = JSON.parse(localStorage.getItem('roles') || '[]');
    if (roles.includes('HR') || roles.includes('ADMIN') || roles.includes('ACCOUNTANT')) {
      // if role is superior, get all projects
      this.apiService.getProjects(this.token, 1, 1000).subscribe((res: any) => {
        if (res && res.result && Array.isArray(res.result.data)) {
          this.projects = res?.result?.data;
          this.projectOptions = this.projects.map((project: any) => ({ label: project.projectName, value: project.id }));
        }
      });
    }
    this.performerId = localStorage.getItem('userId') || '';
    this.performerName = JSON.parse(localStorage.getItem('user_state') || '{}').fullName || '';
    this.work.performerId = this.performerId;
    this.fetchProjectsByMemberId(this.performerId);
  }

  onTimeChange() {
    this.work.workHours = this.selectedHours + (this.selectedMinutes / 60);
    console.log(this.work.workHours)
  }

  fetchProjectsByMemberId(memberId: string) {
    this.apiService.getProjectsByMemberId(this.token, memberId).subscribe((res: any) => {
      console.log(res)
      this.projects = res?.result;
      this.projectOptions = this.projects.map((project: any) => ({ label: project.projectName, value: project.id }));
    });
  }


  fetchProjectDetail() {
    this.apiService.getProjectDetail(this.token, this.projectId).subscribe((res: any) => {
      this.projectDetail = res?.result;
      this.pmNames = Object.values(this.projectDetail.pmIds).map((pm: any) => pm.fullName) || ["Chưa có quản lý"];
      //get performers name of selected project if currentuser is admin
      this.performerNameOptions = [];
      this.performerList = [];
      if (this.currentUser?.roles?.includes('ADMIN') || this.currentUser?.roles?.includes('HR') || this.currentUser?.roles?.includes('ACCOUNTANT')) {
        this.projectDetail.employeeIds.forEach((employeeId: any) => {
          this.fetchPerformerNameList(employeeId);
        });
      }
    });
  }

  fetchProjectWorkingLogHistory() {
    this.apiService.getProjectWorkingHistory(this.token, this.projectId).subscribe((res: any) => {
      this.projectWorkingHistory = res.data;
      console.log(this.projectWorkingHistory)   
    })
  }

  fetchPerformerNameList(id: string) {
    this.apiService.getProfileByUserId(id).subscribe((res: any) => {      
      if (res && res.fullName) {
        this.performerList.push(res);
        this.performerNameOptions = [...this.performerNameOptions, { label: res.fullName, value: id }]; // Ensure a new reference
    }
    });
  }

  onPerformerChange(event: any) {
    this.work.performerId = event.value
  }

  onProjectChange(event: any) {
    this.projectId = event.value;
    this.fetchProjectDetail();
    this.fetchProjectWorkingLogHistory();
  }

    // getPmName(pmId: string) {
    //     this.apiService.getProfileByUserId(pmId).subscribe((res :any) => {
    //         this.pmNames.push(res?.fullName);
    //     });
    // }

    

    isFormValid(): boolean {
      console.log('Form validation:', {
        performerId: this.work.performerId,
        workHours: this.work.workHours,
        description: this.work.description,
        type: this.work.type,
        projectId: this.work.projectId
      });
      return !!(
        this.work.performerId && 
        this.work.workHours && 
        this.work.description && 
        (this.work.type !== undefined && this.work.type !== null)  && 
        this.work.projectId &&
        (this.selectedHours > 0 || this.selectedMinutes > 0)
      );
    }

    handleAddWork() {
      this.isSubmitted = true;
      console.log(this.isFormValid())
      if (!this.isFormValid()) {
        return;
      }
      this.work.code = "ABC";
      const workDate = moment(this.startDate).tz(this.vietnamTimeZone).format("YYYY-MM-DDTHH:mm:ss");
      this.work.workDate = workDate;
      this.work.reportDate = workDate;
      this.work.status = "PENDING";
      this.work.creatorId = localStorage.getItem("userId") as string;
      console.log(this.work);
      this.apiService.addWork(this.token, this.work).subscribe({
        next: (res: any) => {
          this.router.navigate(['/work'])
        },
        error: (err: any) => {
          console.log(err);
        }
      });
    }

    onWorkTypeChange(event: any) {
      this.work.type = event.value;
      console.log(this.work.type)
    }

    handleSaveDraft(){
      this.isSubmitted = true;
      console.log(this.isFormValid())
      if (!this.isFormValid()) {
        return;
      }
      this.work.code = "ABC";
      const workDate = moment(this.startDate).tz(this.vietnamTimeZone).format("YYYY-MM-DDTHH:mm:ss");
      this.work.workDate = workDate;
      this.work.reportDate = workDate;
      this.work.status = "DRAFT";
      this.work.creatorId = localStorage.getItem("userId") as string;
      console.log(this.work);
      this.apiService.addWork(this.token, this.work).subscribe({
        next: (res: any) => {
          this.router.navigate(['/work'])
        },
        error: (err: any) => {
          console.log(err);
        }
      });
    }

    handleNavigateToWorkList(){
      this.router.navigate(['/work']);
    }

    onDateChange(event: any) {
      this.work.workDate = event.value;
      this.work.reportDate = event.value;
    }

    setActiveTab(tab: string) {
      this.activeTab = tab;
      this.updateUnderline();
    }

   

     //for UI tab navigation
  @ViewChildren('tabLink') tabLinks!: QueryList<ElementRef>;
  ngAfterViewInit() {
    this.updateUnderline();
  }
  getUnderlineStyles() {
    const activeIndex = this.activeTab === 'infor' ? 0 : this.activeTab === 'history' ? 1  : 0;
    const tabElement = this.tabLinks?.get(activeIndex)?.nativeElement;
    if (!tabElement) return {};

    const left = tabElement.offsetLeft;
    const width = tabElement.offsetWidth;
    return { left: `${left}px`, width: `${width}px` };
  }
  private updateUnderline() {
    setTimeout(() => this.getUnderlineStyles(), 0);
  }

  getPerformerName(performerId: string): string {
    return this.performerList.find(option => option.userId === performerId)?.fullName || performerId;
  }
}
