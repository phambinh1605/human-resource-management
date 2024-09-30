import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../services/api/api.service';
import { Department } from '../../models/department.model';
import { TreeNode } from 'primeng/api';
import { OrganizationChartModule } from 'primeng/organizationchart';
import { ButtonComponent } from '../../components/button/button.component';
import { Router } from '@angular/router';

@Component({
  selector: 'app-department-list',
  standalone: true,
  imports: [OrganizationChartModule, CommonModule, ButtonComponent],
  templateUrl: './department-list.component.html',
  styleUrl: './department-list.component.scss'
})
export class DepartmentListComponent implements OnInit {
    departments: Department[] = [];
    rootDepartments: Department[] = [];
    expandedDepartments: Set<number> = new Set();
    token: string = localStorage.getItem('token') || ''  ;

  constructor(private apiService: ApiService, private router: Router) {
  }    
    ngOnInit() {
        this.apiService.getDepartments(this.token).subscribe((data : any) => {
          console.log(data);
        this.departments = data?.data;
        this.rootDepartments = this.departments.filter(d => !d.parentDepartmentId);
    });
  
    }
    
    private createTreeNodes(departments: Department[]): TreeNode[] {
        return departments.map(dept => ({
          label: dept.departmentName,
          data: dept,
          parent: dept.parentDepartmentId ? {
            label: dept.parentDepartmentId,
            data: dept.parentDepartmentId
          } : undefined
        }));
      }


      getChildDepartments(parentId: string ): Department[] {
        return this.departments.filter(d => d.parentDepartmentId && d.parentDepartmentId === parentId);
      }

      toggleExpand(deptId: number) {
        if (this.expandedDepartments.has(deptId)) {
          this.expandedDepartments.delete(deptId);
        } else {
          this.expandedDepartments.add(deptId);
        }
      }

      isExpanded(deptId: number): boolean {
        return this.expandedDepartments.has(deptId);
      }

    // getRootDepartments(): TreeNode[] {
    //     return this.treeNodes.filter(node => !node.parent);
    // }

    // getSubDepartments(parentId: number): TreeNode[] {
    //     return this.treeNodes.filter(node => node.parent && node.parent.data.id === parentId);
    // }

    deleteDepartment(deptId: number) {
        this.apiService.deleteDepartment(this.token, deptId).subscribe((data: any) => {
            this.ngOnInit();
        });
        console.log(deptId);
    }
    navigateAddDepartment() {
        this.router.navigate(['/department/add-department']);
    }


    
}

