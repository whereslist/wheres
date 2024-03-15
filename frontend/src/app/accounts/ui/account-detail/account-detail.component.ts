import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { MatTabChangeEvent, MatTabGroup, MatTabsModule } from '@angular/material/tabs';

import { MatIconModule } from '@angular/material/icon';
import { AccountFormComponent } from '../../feature/account-form/account-form.component';
import { AccountPersonalInfoFormComponent } from '../../feature/account-personal-info-form/account-personal-info-form.component';

@Component({
  selector: 'account-detail',
  standalone: true,
  imports: [MatTabsModule, AccountFormComponent, AccountPersonalInfoFormComponent, MatIconModule],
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
