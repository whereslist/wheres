import {Component} from '@angular/core';
import {MatTabChangeEvent, MatTabsModule} from '@angular/material/tabs';

import {MatSidenavModule} from '@angular/material/sidenav';
import {PersonSettingsComponent} from '../../../person/ui/person-settings/person-settings.component';
import {MatDividerModule} from '@angular/material/divider';
import {TranslateModule} from '@ngx-translate/core';

@Component({
    selector: 'app-my-person',
    imports: [
        MatTabsModule,
        MatSidenavModule,
        PersonSettingsComponent,
        MatDividerModule,
        TranslateModule
    ],
    templateUrl: './my-person.component.html',
    styleUrl: 'my-person.component.css'
})
export class MyPersonComponent {
  indexSelected = 0;

  public onTabChanged(tabChangeEvent: MatTabChangeEvent): void {
    this.indexSelected = tabChangeEvent.index;
    localStorage.setItem('mpx_0', this.indexSelected.toString());
  }

  ngAfterContentInit() {
    const index = localStorage.getItem("mpx_0");
    if (index !== null) {
      this.indexSelected = parseInt(index, 10);
    }
  }

}
