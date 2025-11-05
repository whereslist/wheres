import {Component, inject} from '@angular/core';
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";

@Component({
  selector: 'app-bottom-nav',
  imports: [ButtonComponent],
  templateUrl: './bottom-nav.component.html',
  styleUrl: './bottom-nav.component.css'
})
export class BottomNavComponent {
  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
}
