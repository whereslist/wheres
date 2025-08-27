import { Component } from '@angular/core';
import { MatDividerModule } from '@angular/material/divider';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';
import { AccountSecurityDetailsSettings } from '../../../account-security-detail/ui/account-security-details-settings/account-security-details-settings';

@Component({
    selector: 'app-security-detail',
    imports: [
        MatTabsModule,
        MatSidenavModule,
        MatDividerModule,
        AccountSecurityDetailsSettings
    ],
    templateUrl: './my-security-information.component.html',
    styleUrl: 'my-security-information.component.css'
})
export class MySecurityInformationComponent {
  indexSelected = 0;

  public onTabChanged(tabChangeEvent: MatTabChangeEvent): void {
    this.indexSelected = tabChangeEvent.index;
    localStorage.setItem('lastTabUser', this.indexSelected.toString());
  }

  ngAfterContentInit() {
    const index = localStorage.getItem("lastTabUser");
    if (index !== null) {
      console.log("Restoring index", index);
      this.indexSelected = parseInt(index, 10);
    }
  }
}
