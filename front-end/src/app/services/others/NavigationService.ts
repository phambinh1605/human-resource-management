import { Injectable } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { Location } from '@angular/common';

@Injectable({
  providedIn: 'root'
})
export class NavigationService {
  private history: string[] = [];
  private currentIndex = -1;

  constructor(private router: Router, private location: Location) {
    this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        this.currentIndex++;
        this.history = this.history.slice(0, this.currentIndex);
        this.history.push(event.urlAfterRedirects);
      }
    });
  }

  back(): void {
    if (this.currentIndex > 0) {
      this.currentIndex--;
      this.location.back();
    }
  }

  forward(): void {
    if (this.currentIndex < this.history.length - 1) {
      this.currentIndex++;
      this.location.forward();
    }
  }

  canGoForward(): boolean {
    return this.currentIndex < this.history.length - 1;
  }
}