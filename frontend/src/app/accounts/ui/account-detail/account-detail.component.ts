import { Component } from '@angular/core';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';

import { MatIconModule } from '@angular/material/icon';
import { AccountBasicInformationFormComponent } from '../../feature/my-account-form/account-basic-information-form.component';
import { AccountSettingFormComponent } from '../../feature/setting-form/account-setting-form.component';
import { PersonalInformationFormComponent } from '../../feature/personal-information-form/personal-information-form.component';

@Component({
  selector: 'account-detail',
  standalone: true,
  imports: [
    MatTabsModule,
    AccountBasicInformationFormComponent,
    PersonalInformationFormComponent,
    AccountSettingFormComponent,
    MatIconModule
  ],
  templateUrl: './account-detail.component.html'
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
