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
    PaginatorModule
  ],
  templateUrl: './timesheet-check.component.html',
  styleUrl: './timesheet-check.component.scss',
  providers: [ApiService]
})


export class TimesheetCheckComponent implements OnInit {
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
}
