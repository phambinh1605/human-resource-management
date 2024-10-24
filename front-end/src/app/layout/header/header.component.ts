import { Component, OnInit, HostListener, ChangeDetectorRef, AfterContentChecked, AfterViewInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SearchBarComponent } from '../../components/search-bar/search-bar.component';
import { ButtonComponent } from '../../components/button/button.component';
import { AvatarModule } from 'primeng/avatar';
import { AvatarGroupModule } from 'primeng/avatargroup';
import { BadgeModule } from 'primeng/badge';
import { CommonModule, Location } from '@angular/common';
import { UserStore } from '../../../store';
import { User } from '../../models/user.model';
import { AuthService } from '../../services/api/auth.service';
import { MessageService } from 'primeng/api';
import { Observable, of } from 'rxjs';
import { CONFIG } from '../../utils/api-path';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [SearchBarComponent, ButtonComponent, AvatarGroupModule, 
    AvatarModule, BadgeModule, RouterLink, CommonModule ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
  providers: [MessageService]
})

export class HeaderComponent implements OnInit {
  currentRoute: String = '';
  username: String = localStorage.getItem('username') || ''
  user : User = {} as User
  avatar: string = localStorage.getItem('avatar') || ''
  userId: string = localStorage.getItem('userId') || '';
  roles: string[] = JSON.parse(localStorage.getItem('roles') || '[]');
  isDropdownOpen = false;
  token: string = localStorage.getItem('token') || '';
  isLoading: boolean = true;
  user$!: Observable<User | null>;
  CONFIG = CONFIG;
  constructor(
    private router: Router, 
    private route: ActivatedRoute, 
    private userStore: UserStore,
    private authService: AuthService,
    private location: Location,
  ) {}
  

  ngOnInit(): void {
    // Initialize currentRoute with the URL
    this.currentRoute = this.router.url;
    this.user$ = this.userStore.getUser();
    this.user$.subscribe((user) => {
      this.user = user || {} as User;
      console.log("user header", this.user);
    });
    
    // Subscribe to route changes
    this.router.events.subscribe(() => {
      this.currentRoute = this.router.url;
    });

    // Alternatively, use ActivatedRoute to capture dynamic segments if needed
    this.route.url.subscribe(() => {
      this.currentRoute = this.router.url;
    });
  }

  //handle go back navigation
  goBack() : void {
    this.location.back();
  }

  toggleDropdown(): void {
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  //handle click outside dropdown
  @HostListener('document: click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    const dropdownElement = (event.target as HTMLElement).closest('.dropdown');
    if(!dropdownElement) {
      this.isDropdownOpen = false;
    }
  }  

  navigateToLogin() {
    this.router.navigate(['/login']);
  }
  navigateToWorkDeclare(){
    this.router.navigate(['/add-work'])
  }
  changePassword(): void {
    this.router.navigate(['/change-password', this.userId]);
  }
  logout(): void {
    this.authService.logout(this.token).subscribe(
      () => {
        // Handle successful logout
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        localStorage.removeItem('user_state');
        localStorage.removeItem('userId');
        this.userStore.clearUser();
        this.router.navigate(['/login']);
      },
      (error) => {
        // Handle logout error
        console.error('Logout failed', error);
      }
    );
    this.isDropdownOpen = false;
  }
}



