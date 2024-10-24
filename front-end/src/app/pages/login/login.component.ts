import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/api/auth.service';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { ApiService } from '../../services/api/api.service';
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
import { LayoutComponent } from '../../layout/layout.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, ToastModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
  providers: [MessageService]
})

export class LoginComponent {
  username: string = ''
  password: string = ''
  user: User = {} as User
  showPassword: boolean = false;

  constructor(
     private router: Router, 
     private authService: AuthService,
     private messageService: MessageService,
     private apiService : ApiService,
     private userStore : UserStore
    ) {}

  handleLogin(event: Event) {
    event.preventDefault();
    const loginData = {
      username: this.username,
      password: this.password
    }
    
    this.authService.login(loginData.username, loginData.password).subscribe({
      next: (res) => {
        const token = res.result?.token;
        localStorage.setItem('token', token);
        localStorage.setItem('username', res.result?.username)
        localStorage.setItem('userId', res.result?.id)
        // Extract role from token
        if (token) {
          const tokenParts = token.split('.');
          if (tokenParts.length === 3) {
            const payload = JSON.parse(atob(tokenParts[1]));
            if (payload && payload.scope) {
              const roles = payload.scope;
              const processedRoles = Array.isArray(roles) 
                ? roles.map((role: string) => role.replace('ROLE_', ''))
                : typeof roles === 'string' 
                  ? [roles.replace('ROLE_', '')] 
                  : [];
              localStorage.setItem('roles', JSON.stringify(processedRoles));
              this.user.roles = processedRoles;
            }
          }
        }

        this.apiService.getProfileByUserId(res.result?.id).subscribe({
          next: (res) => {
            if (res) {
            this.user.userId = res?.userId
            this.user.username = res?.username
            this.user.avatar = res?.avatar || ''
            this.user.fullName = res?.fullName
            this.user.email = res?.email
            this.user.phoneNumber = res?.phoneNumber
            // this.user.departmentIds = res?.department
            this.user.userStatus = res?.userStatus
            localStorage.setItem('user_state', JSON.stringify(this.user))
            this.userStore.setUser(this.user)
            this.router.navigateByUrl('/home');
            }
          },
          error: (error) => {
            this.userStore.setUser(this.user);
            this.router.navigateByUrl('/home');
          }
        })
      },
      error: (error) => {
        console.log(error)
        this.messageService.add({
          severity: 'error',
          summary: 'Đăng nhập thất bại',
          detail: 'Vui lòng kiểm tra lại thông tin đăng nhập.'
        });
      }
    });
  }

  togglePasswordVisibility() {
    this.showPassword = !this.showPassword;
  }

}
