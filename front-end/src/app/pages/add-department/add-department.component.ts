import { Component, OnInit } from '@angular/core';
import { Department } from '../../models/department.model';
import { ApiService } from '../../services/api/api.service';
import { DropdownModule } from 'primeng/dropdown';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { animate, style, transition, trigger } from '@angular/animations';
import { ModalComponent } from '../../components/modal/modal.component';
import { Profile } from '../../models/profile.model';
import { ButtonComponent } from '../../components/button/button.component';
@Component({
  selector: 'app-add-department',
  standalone: true,
  imports: [DropdownModule, CommonModule, FormsModule, ModalComponent, ButtonComponent],
  templateUrl: './add-department.component.html',
  styleUrl: './add-department.component.scss',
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

export class AddDepartmentComponent implements OnInit{
  token = localStorage.getItem('token') as string;
  departments: Department[] = [];
  department: Department = {} as Department;
  selectedDepartment: Department = {} as Department;
  selectedDepartmentId: string = '';
  departmentOptions: { label: string, value: string }[] = [];
  isModalOpen: boolean = false;
  profiles: Profile[] = [];
  checkedProfiles: Profile[] = [];

  constructor(private apiService: ApiService) {}
  ngOnInit(): void {
    this.apiService.getDepartments(this.token).subscribe((data: any) => {
      this.departments = data?.data;
      this.departmentOptions = this.departments.map((department: any) => ({ label: department.departmentName, value: department.id }));
    });
    this.fetchProfiles();
    this.selectedDepartmentId = this.selectedDepartment.id;
  }


  handleSubmit() {
    this.apiService.addDepartment(this.token, this.department)
    .subscribe((res : any) => {
      console.log("res", res);
    },
    (err) => {
      console.log("err", err);
    })
  }

  onDepartmentChange(event: any) {
    this.selectedDepartment = event.value;
  }
  openModal() {
    this.isModalOpen = true;
  }

  closeModal() {
    this.isModalOpen = false;
  }
  showCheckedProfiles(profiles: Profile[]) {
    this.checkedProfiles = profiles;
    this.department.memberIds = this.checkedProfiles.map(profile => profile.userId);
  }
  getEmployeeDisplay(): string {
    return this.checkedProfiles.length === 0 
      ? 'Thêm thành viên' 
      : this.checkedProfiles.map(profile => profile.fullName).join(', ');
  }

  
  fetchProfiles(): void {
    this.apiService.getProfiles(this.token, 1, 1000).subscribe({
      next: (res: any) => {
        if (res && res.result && Array.isArray(res.result.data)) {
          this.profiles = res.result.data;
        } else {
          console.error('Unexpected API response structure:', res);
        }
      },
      error: (err) => {
        console.error('Error fetching profiles:', err);
      }
    })
  }

}
