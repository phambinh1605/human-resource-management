import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_PATH, CONFIG } from '../../utils/api-path';

@Injectable({
  providedIn: 'root'
})

export class AuthService {
  constructor(private http: HttpClient) { }

  //login
login(username: string, password: string) : Observable<any>{
  return this.http.post<any>(CONFIG.GATEWAY+API_PATH.LOGIN, {username, password})
}

//logout
logout(token: string): Observable<any>{
  return this.http.post<any>(CONFIG.GATEWAY+API_PATH.LOGOUT, {token})
}

}




