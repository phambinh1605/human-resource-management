import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api/api.service';
import { UserStore } from '../../../store';
import { User } from '../../models/user.model';
import { ButtonComponent } from '../../components/button/button.component';
import { Observable } from 'rxjs';
import { Location } from '@angular/common';
import { CommonModule } from '@angular/common';
@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [FormsModule, ButtonComponent, CommonModule],
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.scss'
})

export class ChangePasswordComponent implements OnInit{
  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private apiService: ApiService,
    private userStore: UserStore,
    private location: Location,
    private activeRoute: ActivatedRoute
  ){
  }
  token = localStorage.getItem('token') || '';
  user: User = {} as User;
  newPassword: string = '';
  confirmPassword: string = '';
  username: string = '';
  user$!: Observable<User | null> 
  showNewPassword: boolean = false;
  showConfirmPassword: boolean = false;
  passwordsMatch: boolean = false;
  userId: string = '';
  currentUserId : string = localStorage.getItem('userId') || '';


  ngOnInit(): void {
    // this.user$ = this.userStore.getUser();
    // this.user$.subscribe((user) => {
    //   this.user = user || {} as User;
    //   console.log(this.user)
    // });
    this.activeRoute.paramMap.subscribe(params => {
      this.userId = params.get('userId') || '';
      this.apiService.getProfileByUserId(this.userId).subscribe((res: any) => {
        this.user = res;
        console.log(this.user)
      });
    });
  }


  checkPasswordMatch() {
    this.passwordsMatch = this.newPassword === this.confirmPassword;
  }

  onSubmit() {

    if(this.passwordsMatch) {
      this.user.password = this.newPassword;
      console.log(this.user)
      console.log("newPassword", this.newPassword)
      console.log("confirmPassword", this.confirmPassword)
      this.apiService.changeCredentials(this.token, this.userId, this.user).subscribe({
        next: (res: any) => {
          console.log('Change password successfully', res);
          if(this.currentUserId === this.userId) {
            this.userStore.setUser(res.result);
          }
          this.location.back();
        },
        error: (error: any) => {
          console.log('Error when changing password', error);
        }
      })
    }
  }

  toggleNewPasswordVisibility() {
    this.showNewPassword = !this.showNewPassword;
  }
  toggleConfirmPasswordVisibility() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }
  onCancel() {
    this.location.back();
  }
}
