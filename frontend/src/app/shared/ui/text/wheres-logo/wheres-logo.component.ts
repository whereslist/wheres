import { Component, Input } from '@angular/core';

@Component({
    selector: 'wheres-logo',
    imports: [],
    templateUrl: './wheres-logo.component.html',
    styleUrl: './wheres-logo.component.css'
})
export class WheresLogoComponent {
  @Input() fontSize: string = 'x-large';
  @Input() wave: boolean = false;
}
