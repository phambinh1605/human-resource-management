import { Routes } from '@angular/router';
import { LoginComponent } from './pages/login/login.component';
import { HeaderComponent } from './layout/header/header.component';
import { LayoutComponent } from './layout/layout.component';
import { EmployeeListComponent } from './pages/employee-list/employee-list.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { AddUserComponent } from './pages/add-user/add-user.component';
import { HomeComponent } from './pages/home/home.component';
import { EditInfoComponent } from './pages/edit-info/edit-info.component';
import { ChangePasswordComponent } from './pages/change-password/change-password.component';
import { ProjectListComponent } from './pages/project-list/project-list.component';
import { AddProjectComponent } from './pages/add-project/add-project.component';
import { ProjectDetailComponent } from './pages/project-detail/project-detail.component';
import { WorkListComponent } from './pages/work-list/work-list.component';
import { AddWorkComponent } from './pages/add-work/add-work.component';
import { DepartmentListComponent } from './pages/department-list/department-list.component';
import { AddDepartmentComponent } from './pages/add-department/add-department.component';
import { WorkDetailComponent } from './pages/work-detail/work-detail.component';
import { ProjectEditComponent } from './pages/project-edit/project-edit.component';
import { TimesheetListComponent } from './pages/timesheet-list/timesheet-list.component';
import { TimesheetCheckComponent } from './pages/timesheet-check/timesheet-check.component';

export const routes: Routes = [
  {
    path: '',
    component: LayoutComponent,
    children: [
      { path: '', component: HomeComponent },
      { path: 'home', component: HomeComponent },
      { path: 'employee', component: EmployeeListComponent },
      { path: 'profile/edit/:userId', component: EditInfoComponent },
      { path: 'profile/:userId', component: ProfileComponent },
      { path: 'add-user', component: AddUserComponent},
      { path: 'add-project', component: AddProjectComponent},
      { path: 'change-password/:userId', component: ChangePasswordComponent },
      { path: 'project', component: ProjectListComponent},
      { path: 'project/:id', component: ProjectDetailComponent},
      { path: 'project/edit/:id', component: ProjectEditComponent},
      { path: 'department', component: DepartmentListComponent },
      { path: 'department/add-department', component: AddDepartmentComponent },
      { path: 'work', component: WorkListComponent},
      { path: 'add-work', component: AddWorkComponent},
      { path: 'work/:id', component: WorkDetailComponent},
      { path: 'timesheet-list', component: TimesheetListComponent},
      { path: 'timesheet-check', component: TimesheetCheckComponent},
    ]
  },
  { path: 'login', component: LoginComponent },
  { path: '**', redirectTo: 'home', pathMatch: 'full' }
];


