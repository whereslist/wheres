import {Component, Input} from '@angular/core';
import {LinkButtonComponent} from "../../../button/ui/link-button/link-button.component";

@Component({
  selector: 'app-bottom-nav',
  imports: [LinkButtonComponent],
  templateUrl: './bottom-nav.component.html',
  styleUrl: './bottom-nav.component.css'
})
export class BottomNavComponent {
  @Input() isLoggedIn: boolean = false;
}
