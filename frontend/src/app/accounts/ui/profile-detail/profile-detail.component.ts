import { Component } from '@angular/core';
import { MatTabChangeEvent, MatTabsModule } from '@angular/material/tabs';

import { MatIconModule } from '@angular/material/icon';
import { MatSidenavModule } from '@angular/material/sidenav';
import { ProfileFormComponent } from 'src/app/persons/feature/profile-form/profile-form.component';

@Component({
    selector: 'profile-detail',
    standalone: true,
    imports: [
        MatTabsModule,
        MatSidenavModule,
        MatIconModule,
        ProfileFormComponent
    ],
    templateUrl: './profile-detail.component.html',
    styleUrl: 'profile-detail.component.css',
})
export class ProfileDetailComponent {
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