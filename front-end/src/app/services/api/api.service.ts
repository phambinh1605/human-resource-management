import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Profile } from '../../models/profile.model';
import {CONFIG, API_PATH} from '../../utils/api-path'
import { User } from '../../models/user.model';
import { Project } from '../../models/project.model';
import { Work } from '../../models/work.model';
import { Department } from '../../models/department.model';
import { WorkingLog } from '../../models/workingLog.model';
import { Timesheet } from '../../models/timesheet.model';
@Injectable({
  providedIn: 'root'
})
export class ApiService {

  constructor(private http: HttpClient) { }

  private createHeaders(token: String) : HttpHeaders {
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`
    })
  }

  
  //get all profiles
  getProfiles(token: String, page: number, size: number) :Observable<Profile[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Profile[]>(CONFIG.GATEWAY+API_PATH.PROFILES+`?page=${page}&size=${size}`, {headers})
  }

  //filter profiles
  filterProfiles(token: String, page: number, size: number, status: string, role: string, name: string) :Observable<Profile[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Profile[]>(CONFIG.GATEWAY+API_PATH.PROFILE+API_PATH.FILTER_PROFILES+`?page=${page}&size=${size}&status=${status}&role=${role}&name=${name}`, {headers})
  }

  //get profile by userId
  getProfileByUserId(userId: String) : Observable<Profile> {
    return this.http.get<Profile>(`${CONFIG.GATEWAY}${API_PATH.PROFILE}${userId}`)
  }

  //add a new user
  addUser(token: String, formData : FormData) : Observable<User> {
    const headers = this.createHeaders(token)
    return this.http.post<User>(CONFIG.GATEWAY+API_PATH.ADD_USER, formData, {headers})
  }

  //change credentials
  changeCredentials(token: String, userId: String, user: User) : Observable<User> {
    const headers = this.createHeaders(token)
    return this.http.patch<User>(CONFIG.GATEWAY+API_PATH.CHANGE_CREDENTIALS+`/${userId}`, user, {headers})
  }

  //edit profile
  editProfile(formData: FormData, userId: String): Observable<Profile> {
    return this.http.patch<Profile>(`${CONFIG.GATEWAY}${API_PATH.EDIT_PROFILE}/${userId}`, formData)
  }

  //add project 
  addProject(token: String, project: Project) : Observable<Project> {
    const headers = this.createHeaders(token)
    return this.http.post<Project>(CONFIG.GATEWAY+API_PATH.ADD_PROJECT, project, {headers})
  }

  //get all project
  getProjects(token: String, page: number, size: number) : Observable<Project[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Project[]>(CONFIG.GATEWAY+API_PATH.PROJECTS+`?page=${page}&size=${size}`, {headers})
  }

  //filter projects
  filterProjects(token: String, page: number, size: number, status: string, searchTerm: string) :Observable<Project[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Project[]>(CONFIG.GATEWAY+API_PATH.FILTER_PROJECT+`?page=${page}&size=${size}&searchTerm=${searchTerm}&status=${status}`, {headers})
  }

  //delete project
  deleteProject(token: String, projectId: String) : Observable<Project> {
    const headers = this.createHeaders(token)
    return this.http.delete<Project>(CONFIG.GATEWAY+API_PATH.DELETE_PROJECT+`/${projectId}`, {headers})
  }

  //get project detail
  getProjectDetail(token: String, projectId: String) : Observable<Project> {
    const headers = this.createHeaders(token)
    return this.http.get<Project>(CONFIG.GATEWAY+API_PATH.PROJECT_DETAIL+`/${projectId}`, {headers})
  }

  //get projects by member id
  getProjectsByMemberId(token: String, memberId: String) : Observable<Project[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Project[]>(CONFIG.GATEWAY+API_PATH.PROJECT_DETAILS_BY_MEMBER_ID+`/${memberId}`, {headers})
  }


  //edit project
  editProject(token: String, projectId: String, project: Project) : Observable<Project> {
    const headers = this.createHeaders(token)
    return this.http.patch<Project>(CONFIG.GATEWAY+API_PATH.EDIT_PROJECT+`/${projectId}`, project, {headers})
  }

  //get all work
  getWorks(token: String, page: number, size: number) : Observable<Work[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Work[]>(CONFIG.GATEWAY+API_PATH.WORK_LIST+`?page=${page}&size=${size}`, {headers})
  }

  //add work
  addWork(token: String, work: Work) : Observable<Work> {
    const headers = this.createHeaders(token)
    return this.http.post<Work>(CONFIG.GATEWAY+API_PATH.ADD_WORK, work, {headers})
  } 

  //delete work list
  deleteWorks(token: String, workIds: string[]) : Observable<Work> {
    const headers = this.createHeaders(token)
    return this.http.delete<Work>(CONFIG.GATEWAY+API_PATH.DELETE_WORK_LIST, {headers, body: workIds})
  }


   //approve, reject, update work list
   updateWorks(token: String, works: Work[]) : Observable<Work> {
    const headers = this.createHeaders(token)
    return this.http.put<Work>(CONFIG.GATEWAY+API_PATH.APPROVE_WORK_LIST, works, {headers})
  }

  //approve, reject, update a work by id
  updateWorkById(token: String, workId: string, work: Work) : Observable<Work> {
    const headers = this.createHeaders(token)
    return this.http.patch<Work>(CONFIG.GATEWAY+API_PATH.UPDATE_WORK_BY_ID+`/${workId}`, work, {headers})
  }

  //get work detail by id
  getWorkDetail(token: String, workId: string) : Observable<Work> {
    const headers = this.createHeaders(token)
    return this.http.get<Work>(CONFIG.GATEWAY+API_PATH.WORK_DETAIL+`/${workId}`, {headers})
  }

  //get project working history
  getProjectWorkingHistory(token: String, projectId: string) : Observable<WorkingLog[]> {
    const headers = this.createHeaders(token)
    return this.http.get<WorkingLog[]>(CONFIG.GATEWAY+API_PATH.PROJECT_WORKING_HISTORY+`/${projectId}`, {headers})
  }

  //get department by id
  getDepartmentById(token: String, deptId: string) : Observable<Department> {
    const headers = this.createHeaders(token)
    return this.http.get<Department>(CONFIG.GATEWAY+API_PATH.DEPARTMENT_DETAIL, {headers, params: {id: deptId}})
   }
  //get all departments 
  getDepartments(token: String) : Observable<Department[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Department[]>(CONFIG.GATEWAY+API_PATH.DEPARTMENTS, {headers})
  }
  //add department
  addDepartment(token: String, department: Department) : Observable<Department> {
    const headers = this.createHeaders(token)
    return this.http.post<Department>(CONFIG.GATEWAY+API_PATH.ADD_DEPARTMENT, department, {headers})
  }

  //detele department by id
  deleteDepartment(token: String, deptId: number) : Observable<Department> {
    const headers = this.createHeaders(token)
    return this.http.delete<Department>(CONFIG.GATEWAY+API_PATH.DELETE_DEPARTMENT+`/${deptId}`, {headers})
  }

  //post timesheet list
  postTimesheetList(token: String, timesheetList: Timesheet[]) : Observable<Timesheet[]> {
    const headers = this.createHeaders(token)
    return this.http.post<Timesheet[]>(CONFIG.GATEWAY+API_PATH.POST_TIMESHEET_LIST, timesheetList, {headers})
  }

  //get timesheet list
  getTimesheetList(token: String, month: string, year: string, page: number, size: number) : Observable<Timesheet[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Timesheet[]>(CONFIG.GATEWAY+API_PATH.GET_TIMESHEET_LIST+`?month=${month}&year=${year}&page=${page}&size=${size}`, {headers})
  }

  //get timesheets by date
  getTimesheetByDate(token: String, date: string) : Observable<Timesheet[]> {
    const headers = this.createHeaders(token)
    return this.http.get<Timesheet[]>(CONFIG.GATEWAY+API_PATH.GET_TIMESHEET_BY_DATE+`?date=${date}`, {headers})
  }
}
