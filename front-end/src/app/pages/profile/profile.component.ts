import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { Profile } from '../../models/profile.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonComponent } from '../../components/button/button.component';
import { User } from '../../models/user.model';
@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule, CommonModule, ButtonComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss'
})

export class ProfileComponent implements OnInit{
  constructor (private route: ActivatedRoute, private apiService : ApiService) {}
  profile : Profile = {} as Profile;
  user: User = {} as User
  username: string = localStorage.getItem('username') as string;
  ngOnInit(): void {
    const token = localStorage.getItem('token')
    if(token) {
      this.apiService.getProfileByUserName(token, this.username).subscribe(
      (res) => {
        this.profile = res
        console.log(this.profile)
      },

      (error) => {
        console.error('Error fetching profiles:', error);
      }
    )
    } else {
      console.error("No token found!")
    }
  }
}
