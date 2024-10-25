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
import { Observable, tap } from 'rxjs';
import { Timesheet } from '../../models/timesheet.model';
import { DropdownModule } from 'primeng/dropdown';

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
    PaginatorModule, 
    SearchBarComponent,
    DropdownModule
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
  selectedMonth: string = '';
  selectedYear: string = '';
  monthOptions: {label: string, value: string}[] = [];
  yearOptions: {label: string, value: string}[] = [];
  timesheetList: Timesheet[] = [];

  ngOnInit () {
    this.setToCurrentDate();
    this.fetchEmployeeList().subscribe();
    this.generateDaysOfMonth();
    this.fetchTimesheetList().subscribe();
    this.generateMonthOptions();
    this.generateYearOptions();
  }


  onFilterChange() {
    this.fetchTimesheetList().subscribe();
    console.log('filter change')
    console.log(this.selectedMonth, this.selectedYear)
  }
  setToCurrentDate() {
    const currentDate = new Date();

    // Get the current month (add 1 because months are 0-indexed)
    this.selectedMonth = (currentDate.getMonth() + 1).toString().padStart(2, '0'); // e.g., '10' for October
    // Get the current year
    this.selectedYear = currentDate.getFullYear().toString(); // e.g., '2024'
  }
  fetchEmployeeList(): Observable<any> {
    return this.apiService.filterProfiles(this.token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).pipe(
      tap((res: any) => {
        this.totalItems = res?.totalElements;
        this.totalPages = res?.totalPages;
        this.employeeList = res?.content.map((e: Profile) => {
          return{
          ...e,
          roles: e.roles.map((role: string) => convertRole(role)),
        }})
      })
    )
  }

  fetchTimesheetList(): Observable<any> {
    return this.apiService.getTimesheetList(this.token, this.selectedMonth, this.selectedYear, this.currentPage - 1, 3000).pipe(
      tap((res: any) => {
        this.timesheetList = res.data?.content;
        console.log(res)
        console.log(this.timesheetList)
      })
    )
  }
  
  generateMonthOptions() {
    for (let i = 1; i <= 12; i++) {
      this.monthOptions.push({label: i.toString(), value: i.toString()});
    }
  }

  generateYearOptions() {
    for (let i = 2020; i <= new Date().getFullYear(); i++) {
      this.yearOptions.push({label: i.toString(), value: i.toString()});
    }
  }

  onDateChange(event: any) {
    console.log(event)
    this.fetchTimesheetList().subscribe();
  }

  onSearchChange(event: any) {
    this.searchTerm = event;
    this.fetchEmployeeList().subscribe();
  }

  onPageChange(event: any): void {
    this.currentPage = event.page + 1;
    this.itemsPerPage = event.rows;
    this.fetchEmployeeList().subscribe();
  }

  daysInMonth: { date: number, day: string }[] = [];

  fillTimesheetList() {
    this.timesheetList.forEach((timesheet: Timesheet) => {
      console.log(timesheet)
    })
  }

  getWorkHours(employeeId: string, date: string): string {
    const formattedDate = `${this.selectedYear}-${this.selectedMonth.padStart(2, '0')}-${date.toString().padStart(2, '0')}`;
    const timesheet = this.timesheetList.find(t => 
      t.employeeId === employeeId && t.date?.startsWith(formattedDate) 
    );
    return timesheet?.workHours || '';
  }

  calculateTotalWorkDays(employeeId: string): number {
    return this.timesheetList.filter(t => 
      t.employeeId === employeeId && !t.isHoliday && Number(t.workHours) > 0
    ).length;
  }

  calculateHolidays(employeeId: string): number {
    return this.timesheetList.filter(t => 
      t.employeeId === employeeId && t.isHoliday
    ).length;
  }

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
