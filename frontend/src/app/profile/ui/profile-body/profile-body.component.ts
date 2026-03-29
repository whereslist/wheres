import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-profile-body',
  imports: [],
  templateUrl: './profile-body.component.html',
  styleUrl: './profile-body.component.css'
})
export class ProfileBodyComponent {
  @Input() title: string = '';
}
