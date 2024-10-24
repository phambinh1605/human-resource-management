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
import { ButtonComponent } from '../../components/button/button.component';
import { Timesheet } from '../../models/timesheet.model';
import { catchError, forkJoin, Observable, of, switchMap, tap } from 'rxjs';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog.component';
@Component({
  selector: 'app-timesheet-check',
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
    ButtonComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './timesheet-check.component.html',
  styleUrl: './timesheet-check.component.scss',
  providers: [ApiService, DatePipe]
})


export class TimesheetCheckComponent implements OnInit {
  constructor (
    private apiService: ApiService,
    private datePipe: DatePipe
  ) {}

  employeeListByPage: Profile[] = [];
  allEmployeeList: Profile[] = [];
  token = localStorage.getItem('token') || '';
  selectedDate = new Date();
  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 10;
  totalPages: number = 0;
  selectedStatus: string = '';
  selectedRole: string = '';
  searchTerm: string = '';
  timesheetList: Timesheet[] = [];
  pendingTimesheet: Timesheet | null = null;
  timesheet: Timesheet = {
    date: '',
    workHours: '',
    otHours: '',
    isHoliday: false,
    employeeId: ''
  }
  timesheetListByDate: Timesheet[] = [];
  isDialogOpen: boolean = false;
  ngOnInit() {
    this.initializeData().subscribe();
  }

  initializeData(): Observable<any> {
    return forkJoin([
      this.fetchEmployeeList(), // Fetch employee list first
    ]).pipe(
      switchMap(() => this.fetchAllEmployees()), // Then fetch all employees
      switchMap(() => this.fetchTimesheetByDate()), // Then fetch timesheet by date
      switchMap(() => this.timesheetDefaultCheckForAllEmployees()) // Finally check timesheets
    );
  }

  fetchEmployeeList(): Observable<any> {
    return this.apiService.filterProfiles(this.token, this.currentPage - 1, this.itemsPerPage, this.selectedStatus, this.selectedRole, this.searchTerm).pipe(
      tap((res: any) => {
        this.totalItems = res?.totalElements;
        this.totalPages = res?.totalPages;
        this.employeeListByPage = res?.content.map((e: Profile) => ({
          ...e,
          roles: e.roles.map((role: string) => convertRole(role)),
        }));
      }),
      catchError(error => {
        console.error('Error fetching employee list:', error);
        return of(null);
      })
    );
  }

  timesheetDefaultCheckForAllEmployees(): Observable<any> {
    const existingIds = new Set(this.timesheetListByDate.map(t => t.employeeId));
    const newEntries = this.allEmployeeList
      .filter(e => !existingIds.has(e.userId))
      .map(e => ({
        employeeId: e.userId,
        workHours: '8',
        otHours: '0',
        isHoliday: false,
        date: this.datePipe.transform(this.selectedDate, 'yyyy-MM-dd\'T\'HH:mm:ss')
      }));
    return this.apiService.postTimesheetList(this.token, newEntries).pipe(
      tap((res: any) => {
        console.log(res)
        this.timesheetListByDate = [...this.timesheetListByDate, ...newEntries];
      }),
      catchError(error => {
        console.error('Error posting timesheet list:', error);
        return of(null);
      })
    );
  }

  fetchTimesheetByDate(): Observable<any> {
    this.timesheetList = [];
    this.timesheetListByDate = [];
    return this.apiService.getTimesheetByDate(this.token, this.selectedDate.toLocaleDateString('en-GB').replace(/\//g, '-')).pipe(
      tap((res: any) => {
        this.timesheetListByDate = res.data;
      }),
      catchError(error => {
        console.error('Error fetching timesheet by date:', error);
        return of(null);
      })
    );
  }

  fetchAllEmployees(): Observable<any> {
    return this.apiService.getProfiles(this.token, 1, 1000).pipe(
      tap((res: any) => {
        this.allEmployeeList = res.result?.data;
        console.log(this.allEmployeeList)
      }),
      catchError(error => {
        console.error('Error fetching all employees:', error);
        return of(null);
      })
    );
  }



  checkTimesheet(id: string, workHours: string, otHours: string, isHoliday: boolean, event: any) {
    this.isDialogOpen = true;
    // Store the timesheet details in a temporary variable for confirmation
    this.pendingTimesheet = {
      employeeId: id,
      workHours: workHours,
      otHours: otHours,
      isHoliday: isHoliday,
      date: this.datePipe.transform(this.selectedDate, 'yyyy-MM-dd\'T\'HH:mm:ss')
    };
  }
  
  saveTimesheet() {
    // Find the existing timesheet for the given employee ID and date
    const sheetIndex = this.timesheetList.findIndex(sheet => 
      sheet?.employeeId === this.pendingTimesheet?.employeeId &&
      sheet?.date === this.pendingTimesheet?.date
    );
  
    if (sheetIndex !== -1) { // If the timesheet exists
      const sheet = this.timesheetList[sheetIndex];
  
      // Update work hours if different
      if (sheet?.workHours !== this.pendingTimesheet?.workHours) {
        console.log("Updating work hours");
        sheet.workHours = this.pendingTimesheet?.workHours || '';
      } else {
        console.log("No update needed for work hours");
      }
  
      // Update OT hours and holiday status if necessary
      sheet.otHours = this.pendingTimesheet?.otHours || '';
      sheet.isHoliday = this.pendingTimesheet?.isHoliday || false;
  
    } else { // If the timesheet does not exist, create a new entry
      console.log("Creating a new timesheet entry");
      this.timesheetList.push(this.pendingTimesheet as Timesheet);
    }
  
    // Close the dialog and save changes
    this.isDialogOpen = false;
    this.postTimesheet(); // Call your API to save the timesheet
  }
  
  cancelTimesheet() {
    this.isDialogOpen = false;
    this.pendingTimesheet = null; // Clear pending timesheet data
  }

  postTimesheet() {
    this.apiService.postTimesheetList(this.token, this.timesheetList).subscribe((res: any) => {
      console.log(res);
      this.isDialogOpen = false;
    })
  }

  onPageChange(event: any): void {
    this.currentPage = event.page + 1;
    this.itemsPerPage = event.rows;
    this.fetchEmployeeList().subscribe();
  }



  isChecked(employeeId: string, workHours: string): boolean {
    return !!this.timesheetListByDate.find(t => t.employeeId === employeeId && t.workHours === workHours);
  }

  onDateChange(event: any) {
    this.selectedDate = event;
    console.log(this.selectedDate.toLocaleDateString('en-GB'));
    this.fetchTimesheetByDate().pipe(
      switchMap(() => this.timesheetDefaultCheckForAllEmployees())
    ).subscribe();
  }

  onSearchChange(event: any) {
    console.log(event)
    this.searchTerm = event;
    this.fetchEmployeeList().subscribe();
  }

  

}
