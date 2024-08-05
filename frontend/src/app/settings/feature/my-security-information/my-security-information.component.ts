import { Component } from '@angular/core';
import { MatDividerModule } from '@angular/material/divider';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';
import { SecurityInformationFormComponent } from 'src/app/accounts/feature/security-information-form/security-information-form.component';

@Component({
  selector: 'security-detail',
  standalone: true,
  imports: [
    MatTabsModule,
    MatSidenavModule,
    MatDividerModule,
    SecurityInformationFormComponent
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
