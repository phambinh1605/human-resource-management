import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Profile } from '../models/profile.model';
import {CONFIG, API_PATH} from '../utils/api-path'
import { User } from '../models/user.model';
@Injectable({
  providedIn: 'root'
})
export class ApiService {

  constructor(private http: HttpClient) { }


  //get all profiles
  getProfiles(token: String) :Observable<Profile[]> {
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get<Profile[]>(CONFIG.GATEWAY+API_PATH.PROFILES, {headers})
  }
  //get profile by username
  getProfileByUserName(token: String, username: String) : Observable<Profile> {
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });
    return this.http.get<Profile>(`${CONFIG.GATEWAY}${API_PATH.PROFILE}/${username}`, {headers})
  }

  //add a new user
  addUser(user: User) : Observable<User> {
    return this.http.post<User>(CONFIG.GATEWAY+API_PATH.ADD_USER, user)
  }


}
