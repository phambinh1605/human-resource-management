import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [],
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss'
})

export class ConfirmDialogComponent {
  @Input() title: string = '';
  @Input() message: string = '';
  @Input() confirmButtonText: string = '';
  @Input() cancelButtonText: string = '';
  @Input() isDialogOpen : boolean = false;
  @Input() isPossitive: boolean = false;

  @Output() confirmEvent: EventEmitter<void> = new EventEmitter<void>();
  confirm(): void {
    this.confirmEvent.emit();
  }
  
  @Output() cancelEvent: EventEmitter<void> = new EventEmitter<void>();
  cancel(): void {
    this.cancelEvent.emit();
  }
}
