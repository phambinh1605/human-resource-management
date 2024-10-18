import { CommonModule, DatePipe, Location } from '@angular/common';
import { Component, ElementRef, Input, OnInit, QueryList, ViewChildren } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { DropdownModule } from 'primeng/dropdown';
import { ModalComponent } from '../../components/modal/modal.component';
import { ApiService } from '../../services/api/api.service';
import { Project } from '../../models/project.model';
import { ButtonComponent } from '../../components/button/button.component';
import { Work } from '../../models/work.model';
import { UserStore } from '../../../store';
import { Observable, switchMap, tap } from 'rxjs';
import { User } from '../../models/user.model';
import moment from 'moment-timezone';
import { ActivatedRoute, Router } from '@angular/router';
import { Profile } from '../../models/profile.model';
import { NgScrollbarModule } from 'ngx-scrollbar';
import { WorkingLog } from '../../models/workingLog.model';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';
import { animate, style, transition, trigger } from '@angular/animations';

@Component({
  selector: 'app-work-detail',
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
    NgScrollbarModule,
    ConfirmDialogComponent
  ],
  templateUrl: './work-detail.component.html',
  styleUrl: './work-detail.component.scss',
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

export class WorkDetailComponent implements OnInit{
    token = localStorage.getItem('token') || '';
    activeTab: string = 'infor';
    vietnamTimeZone = 'Asia/Ho_Chi_Minh';
    startDate = new Date();
    projects : Project[] = [];
    projectDetail : Project = {} as Project;
    projectId: string = '';
    projectOptions: { label:string, value:string} [] = [] 
    workId: string = '';
    isLoading: boolean = true;
    isEdit: boolean = false;
    // if current user is employee
    performerId: string = '';
    performerName: string = '';

    // if current user is admin or manager,...
    performerList: Profile[] = [];
    performerNameList: string[] = [];
    performerNameOptions: { label:string, value:string} [] = [];

    pmName: string = '';
    work : Work = {} as Work ;
    workType: string = '';
    workTypeOptions: { label:string, value:number} [] = [
      {label: 'Hành chính', value: 0},
      {label: 'OT', value: 1},
    ] 
    user$!: Observable<User | null>;
    currentUser: User | null = null;
    workHourOptions: { label:string, value:number} [] = [
      {label: '2', value: 2},
      {label: '4', value: 4},
      {label: '6', value: 6},
      {label: '8', value: 8},
      {label: '10', value: 10},
      {label: '12', value: 12},
    ]
    workingLog: WorkingLog = {} as WorkingLog;
    projectWorkingHistory: any[] = [];
    showConfirmRejectDialog: boolean = false;
    showConfirmApproveDialog: boolean = false;
    constructor(
      private apiService: ApiService,
      private userStore: UserStore,
      private router: Router,
      private location: Location,
      private route: ActivatedRoute,
    ){
      this.work.status = "DRAFT",
      this.userStore.getUser().subscribe((user) => {
        this.currentUser = user;
      });
    }

    ngOnInit(): void {
      this.workId = this.route.snapshot.params['id'];
      const roles = JSON.parse(localStorage.getItem('roles') || '[]');
      if (!roles.includes('ADMIN')) {
        this.performerId = localStorage.getItem('userId') || '';
        this.performerName = JSON.parse(localStorage.getItem('user_state') || '{}').fullName || '';
        this.work.performerId = this.performerId;
      }
      this.initializeData();
    }

    
    private initializeData(): void {
      this.fetchAllProjects().pipe(
        switchMap(() => this.fetchWorkDetail()),
        switchMap(() => this.fetchProjectDetail(this.work.projectId)),
        switchMap(() => this.fetchProjectWorkingLogHistory())
      ).subscribe({
        next: () => {
          this.isLoading = false;
          console.log('All data fetched successfully')
        },
        error: (err) => {
          this.isLoading = true;
          console.error('Error fetching data:', err)
        }
      });
    }
    
  

  private fetchWorkDetail(): Observable<any> {
    return this.apiService.getWorkDetail(this.token, this.workId).pipe(
      tap((res: any) => {
        this.work = res?.data;
        console.log('Work type:', typeof this.work.type);
      })
    );
  }

  private fetchAllProjects(): Observable<any> {
    return this.apiService.getProjects(this.token, 1, 1000).pipe(
      tap((res: any) => {
        this.projects = res?.result?.data;
        this.projectOptions = this.projects.map((project: any) => 
          ({ label: project.projectName, value: project.id }));
      })
    );
  }

  private fetchProjectDetail(id: string): Observable<any> {
    return this.apiService.getProjectDetail(this.token, id).pipe(
      tap((res: any) => {
        this.projectDetail = res?.result;
        console.log('Project detail:', this.projectDetail);
        // this.getPmName(this.projectDetail.pmId);  
        //get performers name of selected project if currentuser is admin
        if (this.currentUser?.roles?.includes('ADMIN')) {
        this.performerNameOptions = [];
        this.performerList = [];
        this.projectDetail.employeeIds.forEach((employeeId: any) => {
          this.fetchPerformerNameList(employeeId);
        });
      }
      })
    );
  }

  private fetchProjectWorkingLogHistory(): Observable<any> {
    return this.apiService.getProjectWorkingHistory(this.token, this.work.projectId).pipe(
      tap((res: any) => {
        this.projectWorkingHistory = res?.data;
        console.log('Project working history:', this.projectWorkingHistory);
      })
    );
  }

  fetchPerformerNameList(id: string) {
    this.apiService.getProfileByUserId(id).subscribe((res: any) => {      
      if (res && res.fullName) {
        this.performerList.push(res);
        this.performerNameOptions = [...this.performerNameOptions, { label: res.fullName, value: id }]; // Ensure a new reference
        console.log("perfromer")
    }
    });
  }

  onPerformerChange(event: any) {
    this.work.performerId = event.value
  }

  onProjectChange(event: any) {
    this.projectId = event.value;
    this.fetchProjectDetail(this.projectId).subscribe();
    this.fetchProjectWorkingLogHistory().subscribe();
  }

    getPmName(pmId: string) {
        this.apiService.getProfileByUserId(pmId).subscribe((res :any) => {
            this.pmName = res?.fullName;
        });
    }

    onWorkTypeChange(event: any) {
        this.work.type = event.value;
        console.log('Work type:', this.work.type);
    }

    handleAddWork() {
      this.work.code = "ABC";
      const workDate = moment(this.startDate).tz(this.vietnamTimeZone).format("YYYY-MM-DDTHH:mm:ss");
      this.work.workDate = workDate;
      this.work.reportDate = workDate;
      this.work.status = "PENDING"; // Ensure the status is set to PENDING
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

    handleApproveWork() {
      this.workingLog = {
        statusOld: this.work.status,
        statusNew: 'APPROVED',
        descriptionOld: this.work.description,
        descriptionNew: this.work.description,
        note: 'Đã duyệt công việc!',
        id: this.work.id,
        objectId: this.work.id,
        objectName: this.work.projectName,
        workHourOld: this.work.workHours.toString(),
        workHourNew: this.work.workHours.toString()
      }
      this.work.status = "APPROVED";
      this.work.workingLog = this.workingLog
      this.apiService.updateWorkById(this.token, this.workId, this.work).subscribe({
        next: (res: any) => {
          console.log(res)
          // this.router.navigate(['/work'])
          this.ngOnInit()
          this.showConfirmApproveDialog = false;
        },
        error: (err: any) => {
          console.log(err);
        }
      });
    }

    handleRejectWork() {
      this.workingLog = {
        statusOld: this.work.status,
        statusNew: 'REJECTED',
        descriptionOld: this.work.description,
        descriptionNew: this.work.description,
        note: 'Work rejected!',
        id: this.work.id,
        objectId: this.work.id,
        objectName: this.work.projectName,
        workHourOld: this.work.workHours.toString(),
        workHourNew: this.work.workHours.toString()
      }
      this.work.status = "REJECTED";
      this.work.workingLog = this.workingLog
      this.apiService.updateWorkById(this.token, this.workId, this.work).subscribe({
        next: (res: any) => {
          console.log(res)
          // this.router.navigate(['/work'])
          this.ngOnInit()
          this.showConfirmRejectDialog = false;
        },
        error: (err: any) => {
          console.log(err);
        }
      });
    }

    handleNavigateToWorkList() {
      this.router.navigate(['/work'])
    }

    onDateChange(event: any) {
      this.work.workDate = event.value;
      this.work.reportDate = event.value;
    }

    setActiveTab(tab: string) {
      this.activeTab = tab;
      this.updateUnderline();
    }
    cancel() {
      this.showConfirmRejectDialog = false;
      this.showConfirmApproveDialog = false;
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
    return this.performerNameOptions.find(option => option.value === performerId)?.label || performerId;
  }
}

