import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api/api.service';
import { User } from '../../models/user.model';
import { CommonModule } from '@angular/common';
import { ButtonComponent } from '../../components/button/button.component';
import { MultiSelectModule } from 'primeng/multiselect';
import { DropdownModule } from 'primeng/dropdown';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { Department } from '../../models/department.model';
@Component({
  selector: 'app-add-user',
  standalone: true,
  imports: [FormsModule, CommonModule, ButtonComponent, MultiSelectModule, DropdownModule],
  templateUrl: './add-user.component.html',
  styleUrl: './add-user.component.scss',
  providers: [MessageService]
})

export class AddUserComponent implements OnInit {
  ngOnInit(): void {
    this.fetchDepartments();
  }

  rolesList = [
    { label: 'Nhân viên', value: 'EMPLOYEE' },
    { label: 'Nhân sự', value: 'HR' },
    { label: 'Quản lý dự án', value: 'PM' },
    { label: 'Kế toán', value: 'ACCOUNTANT' },
    { label: 'Giám đốc', value: 'DIRECTOR' },
    { label: 'Admin', value: 'ADMIN' },
  ];

  statusList = [
    { label: 'ONLINE', value: 'ONLINE' },
    { label: 'OFFLINE', value: 'OFFLINE' },
  ]

  selectedRoles: string[] = []; 
  selectedStatus: string = ''; 
  user: User = {} as User

  departments: Department[] = [];
  department: Department = {} as Department;
  selectedDepartmentId: string = '';
  departmentOptions: { label: string, value: string }[] = [];

  imageSrc: string | ArrayBuffer | null = null;
  defaultImage: string = '/img/default-avt.jpg';

  isGoBack: boolean = false;
  confirmPassword: string = '';
  isSubmitted: boolean = false;
  token : string = localStorage.getItem('token') || '';

  constructor(
    private apiService: ApiService,
    private messageService: MessageService,
    private router: Router,
    private route: ActivatedRoute,
    private location: Location
  ) {}

  fetchDepartments(): void { 
      this.apiService.getDepartments(this.token).subscribe((data: any) => {
      this.departments = data?.data;
      this.departmentOptions = this.departments.map((department: any) => ({ label: department.departmentName, value: department.id }));
      console.log(this.departmentOptions)
    });
  }

  isFormValid(): boolean {
    return !!(this.user.fullName && this.user.phoneNumber && this.user.email && this.user.department && this.selectedRoles.length > 0);
  }

  isPasswordValid(): boolean {
    return this.user.password === this.confirmPassword;
  }


  

onDepartmentChange(event: any): void {
  this.selectedDepartmentId = event.value;
  this.user.department = this.selectedDepartmentId
  console.log(this.user.department)
}


  //custom choosing image input
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
  uploadImage() {
    this.fileInput.nativeElement.click();
  }

  // handle file input
  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      this.previewImage(file);
      this.fileInput.nativeElement.files = input.files; // Set the file input value
    }
  }

  // read and preview image
  private previewImage(file: File) : void {
    const reader = new FileReader();
    reader.readAsDataURL(file)
    reader.onload = () => {
      this.imageSrc = reader.result
    }
  }
  
  
  onStatusChange(event : any): void {
    this.user.userStatus = event.value.value
  }

  onRoleChange(event: any): void {
    this.user.roles = event.value
  }


  async handleAddUser(isGoBack: boolean): Promise<void> { 
    this.isGoBack = isGoBack;
    this.isSubmitted = true;
    if (!this.isFormValid() || !this.isPasswordValid()) {
      return;
    }
    const formData = new FormData();
    // Append the JSON request object
    formData.append('request', new Blob([JSON.stringify(this.user)], { type: 'application/json' }));
    
    // Append the file if it exists, otherwise append the default avatar
    if (this.fileInput.nativeElement.files && this.fileInput.nativeElement.files[0]) {
        formData.append('avatar', this.fileInput.nativeElement.files[0]);
    } else {
        try {
            const res = await fetch(this.defaultImage);
            const blob = await res.blob();
            const defaultFile = new File([blob], 'default-avatar.jpg', { type: 'image/jpeg' });
            formData.append('avatar', defaultFile);
        } catch (error) {
            console.error('Error fetching default image:', error);
            // Handle the error appropriately (e.g., show a message to the user)
            return;
        }
    }
    this.sendFormData(formData);
  }

  private sendFormData(formData: FormData): void {
    this.apiService.addUser(this.token,formData).subscribe(
        res => {
            this.messageService.add({ severity: 'success', summary: 'Success', detail: 'User added successfully' });
            if (this.isGoBack) {
              this.location.back();
            }
        },
        error => {
            this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error when adding user' });
        }
    );
  }

}
