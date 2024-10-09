import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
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
    ButtonComponent
  ],
  templateUrl: './add-work.component.html',
  styleUrl: './add-work.component.scss'
})

export class AddWorkComponent implements OnInit{
    startDate = new Date();
    work : Work = {} as Work ;
    projects : Project[] = [];
    projectDetail : Project = {} as Project;
    token = localStorage.getItem('token') || '';
    projectId: string = '';
    workType: string = '';
    pmName: string = '';
    projectOptions: { label:string, value:string} [] = [] 
    workTypeOptions: { label:string, value:string} [] = [
      {label: 'Hành chính', value: '0'},
      {label: 'OT', value: '1'},
    ] 
    user$!: Observable<User | null>;
    doerId: string = '';
    doerName: string = '';
    constructor(private apiService: ApiService, private userStore: UserStore){
      this.work.status = "DRAFT",
      this.user$ = this.userStore.getUser();
    }

    ngOnInit(): void {
        this.apiService.getProjects(this.token, 1, 1000).subscribe((res :any) => {
          if (res && res.result && Array.isArray(res.result.data)) {
            this.projects = res?.result?.data;
            this.projectOptions = this.projects.map((project: any) => ({ label: project.projectName, value: project.id }));
          }
        });

    const roles = JSON.parse(localStorage.getItem('roles') || '[]');
      if (!roles.includes('ADMIN') && !roles.includes('HR') && !roles.includes('ACCOUNTANT') && !roles.includes('PM')) {
        this.doerId = localStorage.getItem('userId') || '';
        this.doerName = JSON.parse(localStorage.getItem('user_state') || '{}').fullName || '';
        console.log(this.doerName);
      }
    }

    onProjectChange(event: any) {
        this.projectId = event.value;
        this.fetchProjectDetail();
    }

    fetchProjectDetail() {
        this.apiService.getProjectDetail(this.token, this.projectId).subscribe((res :any) => {
            this.projectDetail = res?.result;
            this.getPmName(this.projectDetail.pmId);
        });
    }

    getPmName(pmId: string) {
        this.apiService.getProfileByUserId(pmId).subscribe((res :any) => {
            this.pmName = res?.fullName;
        });
    }

    onWorkTypeChange(event: any) {
        this.workType = event.value;
        this.work.type = this.workType;
    }

    handleAddWork() {
      this.work.code = "ABC";
      this.work.workDate = this.startDate.toISOString();
      this.work.reportDate = new Date().toISOString();
      this.work.status = "PENDING";
      this.work.creatorId = localStorage.getItem("userId") as string;
      this.work.performerId = localStorage.getItem("userId") as string;

      console.log(this.work);
      this.apiService.addWork(this.token, this.work).subscribe({
        next: (res: any) => {
          console.log(res);
        },
        error: (err: any) => {
          console.log(err);
        }
      });
    }

    onDateChange(event: any) {
      this.work.workDate = event.value;
    }

}
