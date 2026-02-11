import {Component, inject, Input} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {LanguageSelectorComponent} from "../../../language/feature/language-selector/language-selector.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {TranslateModule} from "@ngx-translate/core";

@Component({
    selector: 'app-footer',
    imports: [
        RouterLink,
        LanguageSelectorComponent,
        TranslateModule
    ],
    templateUrl: './footer.component.html',
    styleUrl: './footer.component.css'
})
export class FooterComponent {

  private sharedAccountService = inject(SharedAccountService);

  isLoggedIn = this.sharedAccountService.isLoggedIn;
  currentRoute: string = '';

  constructor(private router: Router) {
    this.currentRoute = this.router.url;
  }

  mustShowAboutLink(): boolean {
    return this.currentRoute !== '/' && this.currentRoute !== '/about';
  }

}
