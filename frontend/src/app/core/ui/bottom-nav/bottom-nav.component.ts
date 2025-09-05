import {Component, Input} from '@angular/core';
import {ButtonComponent} from "../../../button/ui/button/button.component";

@Component({
  selector: 'app-bottom-nav',
  imports: [ButtonComponent],
  templateUrl: './bottom-nav.component.html',
  styleUrl: './bottom-nav.component.css'
})
export class BottomNavComponent {
  @Input() isLoggedIn: boolean = false;
}
