import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api/api.service';
import { UserStore } from '../../../store';
import { User } from '../../models/user.model';
import { ButtonComponent } from '../../components/button/button.component';
import { Observable } from 'rxjs';
import { Location } from '@angular/common';
@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [FormsModule, ButtonComponent],
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.scss'

})
export class ChangePasswordComponent implements OnInit{
  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private apiService: ApiService,
    private userStore: UserStore,
    private location: Location
  ){
  }
  user: User = {} as User;
  currentPassword: string = '';
  newPassword: string = '';
  confirmPassword: string = '';
  username: string = '';
  user$!: Observable<User | null> 
  showCurrentPassword: boolean = false;
  showNewPassword: boolean = false;
  showConfirmPassword: boolean = false;
  ngOnInit(): void {
    this.user$ = this.userStore.getUser();
    this.user$.subscribe((user) => {
      this.user = user || {} as User;
      console.log("user header", this.user);
    });
  }

  onSubmit() {
    console.log(this.user)
    const token = localStorage.getItem('token') || '';
    const userId = localStorage.getItem('userId') || '';
    // this.apiService.changeCredentials(token, userId, this.user).subscribe(
    //   (res: any) => {
    //     console.log('Change password successfully', res);
    //     this.router.navigate(['/profile', userId]);
    //   },
    //   error => {
    //     console.log('Error when changing password', error);
    //   }
    // )
    console.log(this.user)
    console.log('Submit');
  }

  toggleCurrentPasswordVisibility() {
    this.showCurrentPassword = !this.showCurrentPassword;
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
