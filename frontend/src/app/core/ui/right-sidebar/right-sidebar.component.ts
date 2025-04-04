import {Component, Input} from '@angular/core';
import {ButtonLinkComponent} from "../../../shared/ui/button/button-link/button-link.component";

@Component({
  selector: 'right-sidebar',
  standalone: true,
  imports: [
    ButtonLinkComponent
  ],
  templateUrl: './right-sidebar.component.html',
  styleUrl: './right-sidebar.component.css'
})
export class RightSidebarComponent {
  @Input() isLoggedIn: boolean = false;
}
