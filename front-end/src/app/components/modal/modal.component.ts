import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ApiService } from '../../services/api/api.service';
import { Profile } from '../../models/profile.model';
import { CommonModule } from '@angular/common';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule } from '@angular/forms';
import { SearchBarComponent } from '../search-bar/search-bar.component';
import { NgScrollbarModule } from 'ngx-scrollbar';
import { ScrollerModule } from 'primeng/scroller';
import { convertRole } from '../../utils/converter';

@Component({
  selector: 'app-modal',
  standalone: true,
  imports: [CommonModule, CheckboxModule, FormsModule, SearchBarComponent, NgScrollbarModule, ScrollerModule],
  templateUrl: './modal.component.html',
  styleUrl: './modal.component.scss',
  providers: [ApiService]
})
export class ModalComponent implements OnInit{
  
  @Input() checkedProfiles: Profile[] = [];
  @Input() profiles: Profile[] = [];
  @Input() title: string = '';

  originalProfiles: Profile[] = [];
  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.fetchProfiles();
  }

  fetchProfiles(){
    if (this.profiles && this.profiles.length > 0) {
      this.originalProfiles = this.profiles.map(profile => ({
        ...profile,
        roles: profile.roles.map((role:string) => convertRole(role)),
        isSelected: this.checkedProfiles.some(p => p.userId === profile.userId)
      }));
      // Initialize profiles with the original list
      this.profiles = [...this.originalProfiles];
      console.log(this.profiles)
    }
  }

  selectProfile(profile: Profile) {
    if(profile.isSelected){
      this.checkedProfiles.push(profile);
    } else {
      this.checkedProfiles = this.checkedProfiles.filter(p => p.userId !== profile.userId);
    }
  }


  @Output() closeModalEvent = new EventEmitter<void>();
  closeModal() {
    this.closeModalEvent.emit();
  };

  @Output() showCheckedProfilesEvent = new EventEmitter<Profile[]>();
  showCheckedProfiles(profiles: Profile[]){
    this.showCheckedProfilesEvent.emit(profiles);
    this.closeModal();
  }

  onSearchChange(search: string):void{
    console.log(search)
    if(!search){
      this.profiles = [...this.originalProfiles];
    } else {
      this.profiles = this.originalProfiles.filter(profile => 
        this.normalizeString(profile.fullName).includes(this.normalizeString(search)));
    }
  }
  // Helper method to normalize strings by removing accents
  normalizeString(str: string): string {
    return str.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  }

}
