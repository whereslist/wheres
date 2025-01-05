import { Component, Input } from '@angular/core';

@Component({
  selector: 'wheres-logo',
  standalone: true,
  imports: [],
  templateUrl: './wheres-logo.component.html',
  styleUrl: './wheres-logo.component.css'
})
export class WheresLogoComponent {
  @Input() fontSize: string = 'inherit';
  @Input() wave: boolean = false;
}
