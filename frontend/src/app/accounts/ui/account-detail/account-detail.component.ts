import { Component } from '@angular/core';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';

import { MatIconModule } from '@angular/material/icon';
import { AccountBasicInformationFormComponent } from '../../feature/account-basic-information-form/account-basic-information-form.component';
import { AccountPersonalInformationFormComponent } from '../../feature/account-personal-information-form/account-personal-information-form.component';
import { AccountSettingFormComponent } from '../../feature/account-setting-form/account-setting-form.component';

@Component({
  selector: 'account-detail',
  standalone: true,
  imports: [MatTabsModule, AccountBasicInformationFormComponent, AccountPersonalInformationFormComponent, AccountSettingFormComponent, MatIconModule],
  templateUrl: './account-detail.component.html',
  styleUrl: '../account-detail.component.css'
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
