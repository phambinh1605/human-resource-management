import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { TableModule } from 'primeng/table';
import { ApiService } from '../../services/api.service';
import { Profile } from '../../models/profile.model';
import { CommonModule } from '@angular/common';
import { PaginatorModule } from 'primeng/paginator';
import { SearchBarComponent } from "../../components/search-bar/search-bar.component";
import { ButtonComponent } from "../../components/button/button.component";
import { PaginatorComponent } from "../../components/paginator/paginator.component";
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-employee-list',
  standalone: true,
  imports: [TableModule, CommonModule, PaginatorModule, SearchBarComponent, ButtonComponent, PaginatorComponent, RouterLink],
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.scss'
})

export class EmployeeListComponent implements OnInit {
  profiles : Profile[] = []
  paginatedProfiles: Profile[] = [];

  totalItems: number = 0;
  currentPage: number = 1;
  itemsPerPage: number = 3;


  constructor(private apiService: ApiService ) {}

  ngOnInit(): void {
    const token = localStorage.getItem('token')
    if(token) {
      this.apiService.getProfiles(token).subscribe(
      (res) => {
        this.profiles = res
      
        this.updatePaginatedProfiles();
      },

      (error) => {
        console.error('Error fetching profiles:', error);
      }
    )
    } else {
      console.error("No token found!")
    }
  }

  updatePaginatedProfiles(): void {
    const start = (this.currentPage - 1) * this.itemsPerPage;
    const end = start + this.itemsPerPage;
    this.paginatedProfiles = this.profiles.slice(start, end);
  }
  
  onPageChange(page: number): void {
    this.currentPage = page;
    // Fetch data for the current page or perform other actions
    this.updatePaginatedProfiles();
  }
}
