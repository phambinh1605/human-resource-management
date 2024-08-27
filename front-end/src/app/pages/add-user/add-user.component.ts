import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { User } from '../../models/user.model';
import { CommonModule } from '@angular/common';
import { ButtonComponent } from '../../components/button/button.component';
@Component({
  selector: 'app-add-user',
  standalone: true,
  imports: [FormsModule, CommonModule, ButtonComponent],
  templateUrl: './add-user.component.html',
  styleUrl: './add-user.component.scss'
})
export class AddUserComponent {
  rolesList: string[] = ['ADMIN', 'EMPLOYEE', 'HR', 'PM'];
  user: User = {} as User // Declare as a class property without injecting
  constructor(private apiService: ApiService) {}
  addRole(): void {
    this.user.roles.push(''); // Add an empty role
  }
  removeRole(index: number): void {
    this.user.roles.splice(index, 1); // Remove the role at the given index
  }
  onRoleChange(event: Event): void {
    const role = (event.target as HTMLInputElement).value;
    const isChecked = (event.target as HTMLInputElement).checked;
  
    if (isChecked) {
      this.user.roles.push(role);  // Add role to the array if checked
    } else {
      const index = this.user.roles.indexOf(role);
      if (index > -1) {
        this.user.roles.splice(index, 1);  // Remove role if unchecked
      }
    }
  }
  handleAddUser():void {
    this.apiService.addUser(this.user).subscribe(
      res => {
        console.log('User added successfully', res)
      },
      error => {
        console.log('Error when adding user', error)
        console.log(this.user)
      }
    )
  }
}
