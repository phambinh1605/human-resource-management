import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { User } from '../app/models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserStore {
  private user$ = new BehaviorSubject<User | null>(this.getInitialState());
  
  private getInitialState(): User | null {
    const storedState = localStorage.getItem("user_state");
    return storedState ? JSON.parse(storedState) : null;
  }

  getUser(): Observable<User | null> {
    return this.user$.asObservable();
  }

  setUser(user: Partial<User>): void {
    const newState = { ...this.user$.value, ...user } as User;
    this.user$.next(newState);
    localStorage.setItem("user_state", JSON.stringify(newState));
    console.log(newState);
  }
  
  clearUser(): void {
    const initialState = {
      userId : '',
      username : '',
      password : '',
      fullName : '',
      avatar : '',
      email : '',
      phoneNumber : '',
      roles: [],
      departmentIds : [],
      userStatus: ''
    };
    this.user$.next(initialState);
    
    localStorage.removeItem("user_state");
  }
}
