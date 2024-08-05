import { Component } from '@angular/core';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';

import { MatSidenavModule } from '@angular/material/sidenav';
import { ProfileFormComponent } from 'src/app/persons/feature/profile-form/profile-form.component';
import { MatDividerModule } from '@angular/material/divider';

@Component({
    selector: 'my-profile',
    standalone: true,
    imports: [
        MatTabsModule,
        MatSidenavModule,
        ProfileFormComponent,
        MatDividerModule
    ],
    templateUrl: './my-profile.component.html',
    styleUrl: 'my-profile.component.css',
})
export class MyProfileComponent {
    indexSelected = 0;

    public onTabChanged(tabChangeEvent: MatTabChangeEvent): void {
        this.indexSelected = tabChangeEvent.index;
        localStorage.setItem('pltu', this.indexSelected.toString());
    }

    ngAfterContentInit() {
        const index = localStorage.getItem("pltu");
        if (index !== null) {
            console.log("Restoring index", index);
            this.indexSelected = parseInt(index, 10);
        }
    }

}