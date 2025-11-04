import {Component, inject} from '@angular/core';
import {HeaderComponent} from "../../../core/ui/header/header.component";
import {FooterComponent} from "../../../core/ui/footer/footer.component";
import {RouterOutlet} from "@angular/router";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {AsyncPipe} from "@angular/common";
import {NavbarComponent} from "../../../core/ui/navbar/navbar.component";

@Component({
  selector: 'app-public-layout',
  imports: [
    HeaderComponent,
    FooterComponent,
    RouterOutlet,
    AsyncPipe,
    NavbarComponent,
  ],
  templateUrl: './public-layout.component.html',
  styleUrl: './public-layout.component.css'
})
export class PublicLayoutComponent {
  private sharedAccountService = inject(SharedAccountService);
  user$ = this.sharedAccountService.user$;
}
