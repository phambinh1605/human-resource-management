import { Component, OnInit, ViewChild, ElementRef, Input } from '@angular/core';
import { Profile } from '../../models/profile.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonComponent } from '../../components/button/button.component';
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
import { ApiService } from '../../services/api/api.service';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { Department } from '../../models/department.model';
import {CONFIG} from "../../utils/api-path";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule, CommonModule, ButtonComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
  providers: [ApiService]
})

export class ProfileComponent implements OnInit{
  token = localStorage.getItem('token') as string || '';
  profile : Profile = {} as Profile;
  currentUser: User | null = null;
  userId: string = '';

  constructor (
    private userStore : UserStore,
    private apiService : ApiService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.userStore.getUser().subscribe((user) => {
      this.currentUser = user;
      console.log(this.currentUser);
    });
  }

  ngOnInit(): void {
     this.route.paramMap.subscribe(params => {
      this.userId = params.get('userId') || '';
      if (this.userId) {
        this.apiService.getProfileByUserId(this.userId).subscribe((profile) => {
          this.profile = profile;
          console.log(this.profile);
          this.fetchDepartment(this.profile.departments[0]).subscribe({
            next: (res) => {
              this.profile.departments = res.data.departmentName;
            },
            error: (err) => {
              console.log("Error fetch department: ",err);
            }
          });
        });
      }
     });
  }

  isUserProfile(): boolean | undefined {
    if(this.currentUser?.roles?.includes('HR') || this.currentUser?.roles?.includes('ADMIN') || this.currentUser?.roles?.includes('ACCOUNTANT')) {
      return true;
    } else {
      return this.currentUser?.username === this.profile.username;
    }
  }

  getDepartmentNames(profile: any): string {
    return profile.departments?.map((d: any) => d.departmentName).join(', ') || 'N/A';
  }


  fetchDepartment(deptId: string): Observable<any> {
    return this.apiService.getDepartmentById(this.token, deptId)
  }

  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
  uploadImage() {
    this.fileInput.nativeElement.click();
  }
  onFileSelected(event: any) {
    const file: File = event.target.files[0];
    if (file) {
      // Handle the file upload or preview here
      console.log('Selected file:', file);
    }
  }
  navigateToEditInfo() {
    this.router.navigate([`/profile/edit/${this.userId}`]);
  }

  navigateToChangePassword() {
    this.router.navigate([`/change-password/${this.userId}`]);
  }

  protected readonly CONFIG = CONFIG;
}
