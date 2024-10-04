import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../services/api/api.service';
import { Department } from '../../models/department.model';
import { TreeNode } from 'primeng/api';
import { OrganizationChartModule } from 'primeng/organizationchart';
import { ButtonComponent } from '../../components/button/button.component';
import { Router } from '@angular/router';
import { ModalComponent } from '../../components/modal/modal.component';
import { animate, style, transition, trigger } from '@angular/animations';
import { Profile } from '../../models/profile.model';
import { Observable, take, tap } from 'rxjs';

@Component({
  selector: 'app-department-list',
  standalone: true,
  imports: [OrganizationChartModule, CommonModule, ButtonComponent, ModalComponent
  ],
  templateUrl: './department-list.component.html',
  styleUrl: './department-list.component.scss',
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
export class DepartmentListComponent implements OnInit {
    departments: Department[] = [];
    rootDepartments: Department[] = [];
    childDepartments: Set<string> = new Set();
    departmentMembers: Profile[] = [];
    token: string = localStorage.getItem('token') || ''  ;
    isModalOpen: boolean = false;

  constructor(private apiService: ApiService, private router: Router) {
  } 

  ngOnInit() {
    this.apiService.getDepartments(this.token).subscribe((data: any) => {
      this.departments = data?.data;
      this.rootDepartments = this.departments.filter(d => !d.parentDepartmentId);
      this.childDepartments = new Set(this.departments.map(dept => dept.id));
      console.log(this.departments)
    });
  }

  getChildDepartments(parentId: string): Department[] {
    return this.departments.filter(d => d.parentDepartmentId && d.parentDepartmentId === parentId);
  }


  toggleExpand(deptId: string) {
    if (this.childDepartments.has(deptId)) {
      this.childDepartments.delete(deptId);
    } else {
      this.childDepartments.add(deptId);
    }
  }
  
  isExpanded(deptId: string): boolean {
    return this.childDepartments.has(deptId);
  }

  deleteDepartment(deptId: number) {
    this.apiService.deleteDepartment(this.token, deptId).subscribe((data: any) => {
      this.ngOnInit();
    });
    console.log(deptId);
  }
  editDepartment(deptId: number) {
    // this.router.navigate(['/department/edit-department', deptId]);
  }

  navigateAddDepartment() {
    this.router.navigate(['/department/add-department']);
  }

  showDepartmentMember(deptId: string) {
    this.getDepartmentMembers(deptId);
  }

  closeModal() {
    this.isModalOpen = false;
    this.departmentMembers = [];
  }

  getDepartmentMembers(deptId: string) {
    this.apiService.getDepartmentById(this.token, deptId).subscribe((data: any) => {
        data?.data?.departmentMembers.map((m: any) => {
        this.getMemberProfile(m.memberId).subscribe((data: any) => {
          this.departmentMembers.push(data);
          this.isModalOpen = true;
        });
      });
    }); 
  }

  getMemberProfile(id: string): Observable<Profile> {
    return this.apiService.getProfileByUserId(id);
  }
}

