import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { User } from '../../models/user.model';
import { UserStore } from '../../../store';
@Component({
  selector: 'app-side-bar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './side-bar.component.html',
  styleUrl: './side-bar.component.scss'
  
})
export class SideBarComponent {
  isCollapsed = false 
  user$!: Observable<User | null>;
  currentUser: User | null = null;
  @Output() isCollapsedChange = new EventEmitter<boolean>();

  constructor(private userStore: UserStore, private router: Router) {
    this.userStore.getUser().subscribe((user) => {
      this.currentUser = user;
    });
  }
  toggleSidebar() {
    this.isCollapsed = !this.isCollapsed;  
    this.isCollapsedChange.emit(this.isCollapsed);  
  }
  isEmployeeRouteActive(): boolean {
    return this.router.isActive('/employee', false) || this.router.isActive('/group', false);
  }
 
}
