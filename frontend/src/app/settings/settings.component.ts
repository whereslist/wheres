import { Component } from '@angular/core';
import { MatSidenavModule } from '@angular/material/sidenav';
import { AccountDetailComponent } from '../accounts/ui/account-detail/account-detail.component';
import { AccountFormComponent } from "../accounts/feature/account-form/account-form.component";

@Component({
  selector: 'settings',
  standalone: true,
  imports: [
    MatSidenavModule,
    AccountDetailComponent,
    AccountFormComponent
],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.css'
})
export class SettingsComponent {

}
