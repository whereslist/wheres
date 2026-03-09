import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-profile-neck',
  imports: [],
  templateUrl: './profile-neck.component.html',
  styleUrl: './profile-neck.component.css'
})
export class ProfileNeckComponent {
  @Input() title: string = '';
}
