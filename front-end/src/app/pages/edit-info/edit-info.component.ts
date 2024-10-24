import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { Profile } from '../../models/profile.model';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api/api.service';
import { FormsModule } from '@angular/forms';
import { CommonModule, DatePipe, Location } from '@angular/common';
import { CalendarModule } from 'primeng/calendar';
import { ButtonComponent } from '../../components/button/button.component';
import { UserStore } from '../../../store';
import {CONFIG} from "../../utils/api-path";

@Component({
  selector: 'app-edit-info',
  standalone: true,
  imports: [CommonModule, FormsModule,
    DatePipe, CalendarModule, ButtonComponent, RouterLink],
  templateUrl: './edit-info.component.html',
  styleUrl: './edit-info.component.scss'
})

export class EditInfoComponent implements OnInit{
  profile: Profile = {} as Profile;
  username: string = '';
  imageSrc: string | ArrayBuffer | null = null;
  userId: string = '';
  dob: Date | null = null;
  genderOptions = [
    { label: 'Nam', value: 'MALE' },
    { label: 'Nữ', value: 'FEMALE' }
  ];
  currentUserId: string = localStorage.getItem('userId') || '';

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private apiService: ApiService,
    private userStore: UserStore,
    private location: Location
  ){
    this.userStore.getUser().subscribe((user) => {

    });
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const userId = params.get('userId');
      if (userId) {
        this.userId = userId;
        this.apiService.getProfileByUserId(this.userId).subscribe((profile) => {
          this.profile = profile;
          this.dob = new Date(this.profile.dob);
          console.log(this.profile);
        });
      }
     });
  }

  //custom choosing image input
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;
  uploadImage() {
    this.fileInput.nativeElement.click();
  }

  // handle file input
  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      this.previewImage(file);
      this.fileInput.nativeElement.files = input.files; // Set the file input value
    }
  }


  private previewImage(file: File) : void {
    const reader = new FileReader();
    reader.readAsDataURL(file)
    reader.onload = () => {
      this.imageSrc = reader.result
    }
  }

  handleSelectDate(event: Date) {
    const offset = event.getTimezoneOffset();
    const adjustedDate = new Date(event.getTime() - (offset * 60 * 1000));
    this.profile.dob = adjustedDate.toISOString().split('T')[0];
    console.log("dob",this.profile.dob)
  }

  handleInputDate(event: any) {
    const inputValue = event.target.value;
    if (inputValue) {
      const [day, month, year] = inputValue.split('/').map(Number);
      if (day && month && year) {
        this.dob = new Date(year, month - 1, day);
      } else {
        this.dob = new Date();
      }
    } else {
      this.dob = new Date();
    }
  }



  handleSaveInfo():void {
    const formData = new FormData();
    formData.append('request', new Blob([JSON.stringify(this.profile)], {type: 'application/json'}))
    if( this.fileInput.nativeElement.files && this.fileInput.nativeElement.files[0]){
      this.profile.avatar = this.fileInput.nativeElement.files[0].name;
      formData.append('avatar', this.fileInput.nativeElement.files[0], this.fileInput.nativeElement.files[0].name)
    console.log(this.profile);
    }
  this.sendFormData(formData);
  }

  handleCancel() : void {
    this.location.back();
  }

  private sendFormData(formData: FormData): void {
    this.apiService.editProfile(formData, this.userId).subscribe(
      (res: any) => {
        if(this.userId === this.currentUserId) {
          this.userStore.setUser({ avatar: res?.result?.avatar || '' });
        }
        console.log("avatar",this.profile.avatar)
        this.router.navigate([`/profile/${this.userId}`]);
      },
      error => {
        console.log('Error when updating profile', error);
      }
    )
  }


  protected readonly CONFIG = CONFIG;
}
