import { Component, Input } from '@angular/core';
import { HeaderComponent } from './header/header.component';
import { SideBarComponent } from './side-bar/side-bar.component';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { EmployeeListComponent } from '../pages/employee-list/employee-list.component';
import { HomeComponent } from '../pages/home/home.component';
import { ScrollerModule } from 'primeng/scroller';
import { NgScrollbarModule } from 'ngx-scrollbar';
@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [HeaderComponent, SideBarComponent, CommonModule,
            RouterOutlet, EmployeeListComponent, HomeComponent,
            ScrollerModule, NgScrollbarModule],
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.scss'
})
export class LayoutComponent {
  isSidebarCollapsed = false;

  // Method to handle the sidebar toggle event
  handleSidebarToggle(isCollapsed: boolean) {
    this.isSidebarCollapsed = isCollapsed;
  }
}
