import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { HeaderComponent } from './layout/header/header.component';
import { LayoutComponent } from './layout/layout.component';
import { EmployeeListComponent } from './pages/employee-list/employee-list.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { AddUserComponent } from './pages/add-user/add-user.component';

export const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      { path: 'employee', component: EmployeeListComponent },
      { path: 'profile/:username', component: ProfileComponent },
      { path: 'add-user', component: AddUserComponent },
    ]
  },
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: '**', redirectTo: '' } // Wildcard route for handling 404
];


