import { Component, Input } from '@angular/core';

@Component({
    selector: 'app-logo',
    imports: [],
    templateUrl: './wheres-logo.component.html',
    styleUrl: './wheres-logo.component.css'
})
export class WheresLogoComponent {
  @Input() fontSize: string = 'x-large';
  @Input() wave: boolean = false;
}
