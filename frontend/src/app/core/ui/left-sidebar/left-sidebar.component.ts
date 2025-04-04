import {Component, Input} from '@angular/core';
import {ButtonLinkComponent} from "../../../shared/ui/button/button-link/button-link.component";

@Component({
  selector: 'left-sidebar',
  standalone: true,
  imports: [
    ButtonLinkComponent
  ],
  templateUrl: './left-sidebar.component.html',
  styleUrl: './left-sidebar.component.css'
})
export class LeftSidebarComponent{

  @Input() isLoggedIn!: boolean;

}
