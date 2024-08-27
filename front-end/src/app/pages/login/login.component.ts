import { Component, inject, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})

export class LoginComponent {
  username: string = ''
  password: string = ''
  constructor(private http: HttpClient, private router: Router) {}

  handleLogin(event: Event) {
    event.preventDefault()
    const loginData = {
      username: this.username,
      password: this.password
    }
    this.http.post<any>('http://localhost:4040/api/v1/identity/auth/log-in', loginData).subscribe(
      (res) => {
        localStorage.setItem('token', res.result?.token);
        localStorage.setItem('username', res.result?.username)
        this.router.navigate(['/']);
      },
      (error) => {
        // Handle the error response
        alert('Login failed. Please check your credentials and try again.');
        console.error('Login error:', error);
      }
    )
    
  }
}
