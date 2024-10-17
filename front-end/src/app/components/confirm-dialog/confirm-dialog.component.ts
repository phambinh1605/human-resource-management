import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output, SimpleChanges } from '@angular/core';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss'
})

export class ConfirmDialogComponent {
  @Input() title: string = '';
  @Input() message: string = '';
  @Input() confirmButtonText: string = '';
  @Input() cancelButtonText: string = '';
  @Input() theme: string = '';
  @Input() isDialogOpen : boolean = false;
  @Input() isPossitive: boolean = false;
  @Output() confirmEvent: EventEmitter<void> = new EventEmitter<void>();
  @Output() cancelEvent: EventEmitter<void> = new EventEmitter<void>();



  confirm(): void {
    this.confirmEvent.emit();
  }
  
  cancel(): void {
    this.cancelEvent.emit();
  }

  // ngOnChanges(changes: SimpleChanges): void {
  //   if (changes['isDialogOpen'] && this.isDialogOpen) {
  //     console.log('Dialog shown with properties:', {
  //       title: this.title,
  //       message: this.message,
  //       confirmButtonText: this.confirmButtonText,
  //       cancelButtonText: this.cancelButtonText
  //     });
  //   }
  // }
}
