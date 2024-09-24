import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { Profile } from '../../models/profile.model';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../services/api/api.service';
import { FormsModule } from '@angular/forms';
import { CommonModule, DatePipe } from '@angular/common';
import { DropdownModule } from 'primeng/dropdown';
import { CalendarModule } from 'primeng/calendar';
import { ButtonComponent } from '../../components/button/button.component';
import { UserStore } from '../../../store';
@Component({
  selector: 'app-edit-info',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe, CalendarModule, ButtonComponent],
  templateUrl: './edit-info.component.html',
  styleUrl: './edit-info.component.scss'
})
export class EditInfoComponent implements OnInit{
  profile: Profile = {} as Profile;
  username: string = '';
  imageSrc: string | ArrayBuffer | null = null;
  userId: string = '';
  dob: Date = new Date();
  genderOptions = [
    { label: 'Nam', value: 'MALE' },
    { label: 'Nữ', value: 'FEMALE' }
  ];
  


  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private apiService: ApiService,
    private userStore: UserStore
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

  handleCancel():void {
    this.router.navigate([`/profile/${this.userId}`]);
  }

  private sendFormData(formData: FormData): void {
    this.apiService.editProfile(formData, this.userId).subscribe(
      (res: any) => {
        console.log('Profile updated successfully', res);
        console.log(res)

        this.userStore.setUser({ avatar: res?.result?.avatar || '' });
        console.log("avatar",this.profile.avatar)
        this.router.navigate([`/profile/${this.userId}`]);
      },
      error => {
        console.log('Error when updating profile', error);
      }
    )
  }


  
}
