import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';
@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  standalone: true,
  imports: [CommonModule, RouterModule]

})
export class HomeComponent implements OnInit{
  constructor(private router: Router) {}

  token : string = localStorage.getItem('token') || '';
  features = [
    { icon: 'speed', title: 'Lightning Fast', description: 'Optimized for performance' },
    { icon: 'security', title: 'Secure', description: 'Your data is safe with us' },
    { icon: 'devices', title: 'Cross-platform', description: 'Works on all your devices' },
    { icon: 'update', title: 'Always Updated', description: 'Continuous improvements' }
  ];

  ngOnInit(): void {
    if (this.isTokenExpired(this.token)) {
      localStorage.removeItem('token');
      localStorage.removeItem('username');
      localStorage.removeItem('user_state');
      localStorage.removeItem('userId');
      this.router.navigate(['/login']);
      console.log('Token is expired')
    } else {
      console.log("Token is still valid.");
    }
  }

  // Function to decode the payload
  decodePayload(token: string) {
    if (!token) {
      this.router.navigate(['/login']);
    }
    // Split the token into parts
    const payload = token.split('.')[1];
    const decodedPayload = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(decodedPayload);
}

// Function to check token expiration
  isTokenExpired(token: string) {
    const payload = this.decodePayload(token);
    const currentTime = Math.floor(Date.now() / 1000);
    // Check if the exp claim is less than the current time
    const isExpired = payload.exp < currentTime;    
    // Log the expiration date of the token
    const expirationDate = new Date(payload.exp * 1000);
    console.log('Token expiration date:', expirationDate.toLocaleString());
    return isExpired;
  }
}
