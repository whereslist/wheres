import { Component } from '@angular/core';

import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';
import { SearchInputComponent } from '../../../search/feature/search-input/search-input.component';
import { WheresLogoComponent } from '../../../shared/ui/text/wheres-logo/wheres-logo.component';
import { RouterLink } from '@angular/router';

@Component({
    selector: 'home',
    imports: [
        RouterLink,
        MatButtonModule,
        CommonModule,
        WheresLogoComponent,
        SearchInputComponent
    ],
    templateUrl: './home.component.html',
    styleUrl: './home.component.css'
})
export class HomeComponent {

}
