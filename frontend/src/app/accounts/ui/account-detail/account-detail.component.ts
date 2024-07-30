import { Component } from '@angular/core';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';

import { MatIconModule } from '@angular/material/icon';
import { AccountFormComponent } from '../../feature/account-form/account-form.component';
import { SecurityInformationFormComponent } from '../../feature/security-information-form/security-information-form.component';
import { SecurityDetailComponent } from '../security-detail/security-detail.component';
import { MatSidenavModule } from '@angular/material/sidenav';

@Component({
  selector: 'account-detail',
  standalone: true,
  imports: [
    MatTabsModule,
    AccountFormComponent,
    SecurityInformationFormComponent,
    SecurityDetailComponent,
    MatSidenavModule,
    MatIconModule
  ],
  templateUrl: './account-detail.component.html',
  styleUrl: 'account-detail.component.css',
})
export class AccountDetailComponent {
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
