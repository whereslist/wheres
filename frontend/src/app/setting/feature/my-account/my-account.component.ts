import {Component} from '@angular/core';
import {MatTabChangeEvent, MatTabsModule} from '@angular/material/tabs';
import {AccountSettingsComponent} from '../../../account/ui/account-settings/account-settings.component';
import {MatSidenavModule} from '@angular/material/sidenav';
import {MatDividerModule} from '@angular/material/divider';
import {TranslateModule} from "@ngx-translate/core";

@Component({
  selector: 'app-my-account',
  imports: [
    MatTabsModule,
    AccountSettingsComponent,
    MatSidenavModule,
    MatDividerModule,
    TranslateModule
  ],
  templateUrl: './my-account.component.html',
  styleUrl: 'my-account.component.css'
})
export class MyAccountComponent {
  indexSelected = 0;

  public onTabChanged(tabChangeEvent: MatTabChangeEvent): void {
    this.indexSelected = tabChangeEvent.index;
    localStorage.setItem('lastTabUser', this.indexSelected.toString());
  }

}
