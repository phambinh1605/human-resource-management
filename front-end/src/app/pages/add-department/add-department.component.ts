import { Component, OnInit } from '@angular/core';
import { Department } from '../../models/department.model';
import { ApiService } from '../../services/api/api.service';
import { DropdownModule } from 'primeng/dropdown';
@Component({
  selector: 'app-add-department',
  standalone: true,
  imports: [DropdownModule],
  templateUrl: './add-department.component.html',
  styleUrl: './add-department.component.scss'
})

export class AddDepartmentComponent implements OnInit{
  token = localStorage.getItem('token') as string;
  departments: Department[] = [];

  constructor(private apiService: ApiService) {}
  ngOnInit(): void {
    this.apiService.getDepartments(this.token).subscribe((data: any) => {
      this.departments = data;
    });
  }


  handleSubmit() {
    console.log('submit');
  }
}
