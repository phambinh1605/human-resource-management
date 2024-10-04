import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../services/api/api.service';
import { CommonModule, DatePipe } from '@angular/common';
import { Work } from '../../models/work.model';
import { SearchBarComponent } from '../../components/search-bar/search-bar.component';
import { ButtonComponent } from '../../components/button/button.component';
import { Profile } from '../../models/profile.model';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-work-list',
  standalone: true,
  imports: [CommonModule, DatePipe, SearchBarComponent, ButtonComponent, RouterModule],
  templateUrl: './work-list.component.html',
  styleUrl: './work-list.component.scss'
})


export class WorkListComponent implements OnInit{
  token = localStorage.getItem('token') as string
  page = 0
  size = 10
  works: Work[] = []
  selectedWorks: Work[] = []
  workIds: string[] = []
  doer: Profile = {} as Profile

  constructor(private apiService: ApiService, private router: Router) {}


  ngOnInit(): void {
    this.apiService.getWorks(this.token, this.page, this.size).subscribe({
      next: (res: any) => {
        this.works = res?.data?.content;
        console.log(res.data.content.id)
        this.works.map(work => {
          this.apiService.getProjectDetail(this.token, work.projectId).subscribe({
            next: (res: any) => {
              work.projectName = res?.result?.projectName || 'Chưa có dự án'
            },
            error: (error) => {
              work.projectName = 'Chưa có dự án'
            }
          })
          this.fetchDoers(work)
        })
      },
      error: (error) => {
        console.error('Error fetching works:', error);
      }
    })
  }



  fetchDoers(work: Work) {
    this.apiService.getProfileByUserId(work.performerId).subscribe((res: any) => {
      console.log(res)
      work.performerId = res?.fullName
    })
  }

  toggleSelection(work: Work) {
    if (this.selectedWorks.includes(work)) {
      this.selectedWorks = this.selectedWorks.filter(w => w !== work);
    } else {
      this.selectedWorks.push(work);
    }
    this.workIds = this.selectedWorks.map(work => work.id)
    console.log(this.workIds)
  }

  deleteWorks() {
    this.apiService.deleteWorks(this.token, this.workIds).subscribe({
      next: (res: any) => {
        this.selectedWorks = []
        this.ngOnInit()
      },
      error: (error) => {
        console.error('Error deleting works:', error);
      }
    })
  }

  moveToAddWork() {
    this.router.navigate(['/work/add-work']);
  }
}
