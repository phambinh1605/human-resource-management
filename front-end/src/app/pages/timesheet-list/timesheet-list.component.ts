import { Component, OnInit } from '@angular/core';
import { Profile } from '../../models/profile.model';
import { ApiService } from '../../services/api/api.service';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { convertRole } from '../../utils/converter';
import { NgScrollbarModule } from 'ngx-scrollbar';
import { CalendarModule } from 'primeng/calendar';
import { SearchBarComponent } from '../../components/search-bar/search-bar.component';
import { PaginatorModule } from 'primeng/paginator';
import { PaginatorComponent } from '../../components/paginator/paginator.component';

@Component({
  selector: 'app-timesheet-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    NgScrollbarModule,
    CalendarModule,
    DatePipe,
    SearchBarComponent,
    PaginatorComponent,
    PaginatorModule
  ],
  templateUrl: './timesheet-list.component.html',
  styleUrl: './timesheet-list.component.scss',
  providers: [ApiService]
})


export class TimesheetListComponent implements OnInit {
  constructor (
    private apiService: ApiService,
    
  ) {}
  employeeList: Profile[] = [];
  token = localStorage.getItem('token') || '';
  startDate = new Date();
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  selectedStatus: string = '';
  selectedRole: string = '';
  searchTerm: string = '';


  ngOnInit () {
    this.fetchEmployeeList();
    this.generateDaysOfMonth();

  }

  fetchEmployeeList () {
    this.apiService.filterProfiles(this.token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).subscribe((res : any) => {
      this.totalItems = res?.totalElements;
      this.totalPages = res?.totalPages;
      this.employeeList = res?.content.map((e: Profile) => {
        return{
        ...e,
        roles: e.roles.map((role: string) => convertRole(role)),
    }})
    })
  }

  onDateChange(event: any) {
    console.log(event)
  }
  onSearchChange(event: any) {
    console.log(event)
  }
  onPageChange(event: any): void {
    this.currentPage = event.page + 1;
    this.itemsPerPage = event.rows;
    this.fetchEmployeeList()
  }

  daysInMonth: { date: number, day: string }[] = [];
  data = [
    { name: 'John Doe', role: 'Developer' },
    { name: 'Jane Smith', role: 'Manager' },
    // Add more people data here
  ];


  generateDaysOfMonth() {
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth();
    const daysInMonth = new Date(year, month + 1, 0).getDate(); // Number of days in the current month

    const daysOfWeek = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

    for (let day = 1; day <= daysInMonth; day++) {
      const date = new Date(year, month, day);
      this.daysInMonth.push({
        date: day,
        day: daysOfWeek[date.getDay()] // Day of the week (Sun, Mon, etc.)
      });
    }
  }
}
