import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Router } from '@angular/router';
@Component({
  selector: 'app-side-bar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './side-bar.component.html',
  styleUrl: './side-bar.component.scss'
  
})
export class SideBarComponent {
  constructor(private router: Router) {}
  isCollapsed = false 
  @Output() isCollapsedChange = new EventEmitter<boolean>();
  toggleSidebar() {
    this.isCollapsed = !this.isCollapsed;  
    this.isCollapsedChange.emit(this.isCollapsed);  
  }
  isEmployeeRouteActive(): boolean {
    return this.router.isActive('/employee', false) || this.router.isActive('/group', false);
  }
 
}
