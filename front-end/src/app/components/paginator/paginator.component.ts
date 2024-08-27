import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { PaginatorModule } from 'primeng/paginator';
@Component({
  selector: 'app-paginator',
  standalone: true,
  imports: [PaginatorModule, CommonModule],
  templateUrl: './paginator.component.html',
  styleUrl: './paginator.component.scss'
})
export class PaginatorComponent {
  @Input() totalItems : number = 0;
  @Input() itemsPerPage : number = 1;
  @Input() currentPage : number = 2;
 
  @Output() pageChange = new EventEmitter<number>()

  get totalPages(): number {
    return Math.ceil(this.totalItems / this.itemsPerPage)
  }

  setPage(page: number) : void {
    if ( page < 1 || page > this.totalPages) return;
    this.currentPage = page;
    this.pageChange.emit(this.currentPage)
  }

  get pages() : number[] {
    const pages : number[] = []
    for(let i = 1; i <= this.totalPages; i ++) {
      pages.push(i)
    }
    return pages;
  }
}
