import {Component} from '@angular/core';

import {MatButtonModule} from '@angular/material/button';

import {SearchInputComponent} from '../../../search/feature/search-input/search-input.component';
import {WheresLogoComponent} from '../../../shared/ui/text/wheres-logo/wheres-logo.component';

@Component({
  selector: 'home',
  imports: [
    MatButtonModule,
    WheresLogoComponent,
    SearchInputComponent
],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent {

}
