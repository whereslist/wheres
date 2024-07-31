import { Component } from '@angular/core';
import { MatSidenavModule } from '@angular/material/sidenav';
import { AccountDetailComponent } from '../../../accounts/ui/account-detail/account-detail.component';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatListModule } from '@angular/material/list';

import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ProfileDetailComponent } from 'src/app/accounts/ui/profile-detail/profile-detail.component';

@Component({
  selector: 'settings-detail',
  standalone: true,
  imports: [
    MatSidenavModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatListModule,
    CommonModule,
    RouterModule,
    AccountDetailComponent,
    ProfileDetailComponent,
  ],
  templateUrl: './settings-detail.component.html',
  styleUrl: './settings-detail.component.css'
})
export class SettingsDetailComponent {

}
