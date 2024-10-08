import {Component} from '@angular/core';
import {MatTabChangeEvent, MatTabsModule} from '@angular/material/tabs';

import {MatSidenavModule} from '@angular/material/sidenav';
import {PersonFormComponent} from '../../../persons/feature/person-form/person-form.component';
import {MatDividerModule} from '@angular/material/divider';

@Component({
  selector: 'my-person',
  standalone: true,
  imports: [
    MatTabsModule,
    MatSidenavModule,
    PersonFormComponent,
    MatDividerModule
  ],
  templateUrl: './my-person.component.html',
  styleUrl: 'my-person.component.css',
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
