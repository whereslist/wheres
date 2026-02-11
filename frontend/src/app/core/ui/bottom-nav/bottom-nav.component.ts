import {Component, inject} from '@angular/core';
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {TranslateModule} from "@ngx-translate/core";

@Component({
  selector: 'app-bottom-nav',
  imports: [ButtonComponent, TranslateModule],
  templateUrl: './bottom-nav.component.html',
  styleUrl: './bottom-nav.component.css'
})
export class BottomNavComponent {
  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
}
