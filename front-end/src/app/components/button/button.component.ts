import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-button',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './button.component.html',
  styleUrl: './button.component.scss'
})
export class ButtonComponent {
  @Input() text: string = ''
  @Input() icon_name: string = ''
  @Input() border_color: string = ''
  @Input() bg_color: string = ''
  @Input() text_color: string = ''
  @Input() hover_bg_color: string = ''
  @Input() hover_text_color: string = ''

  
  getButtonClasses() {
    return {
        [this.border_color]: !!this.border_color,
        [this.hover_bg_color]: !!this.hover_bg_color,
        [this.bg_color]: !!this.bg_color
    };
  }
}
