import {Component, Input} from '@angular/core';
import {ButtonLinkComponent} from "../button-link/button-link.component";

@Component({
  selector: 'app-bottom-nav',
  imports: [
    ButtonLinkComponent
  ],
  templateUrl: './bottom-nav.component.html',
  styleUrl: './bottom-nav.component.css'
})
export class BottomNavComponent {
  @Input() isLoggedIn: boolean = false;
}
