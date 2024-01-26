import { Component } from '@angular/core';
import { WheresLogoComponent } from '../wheres-logo/wheres-logo.component';
import { SearchInputComponent } from '../search-input/search-input.component';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'home',
  standalone: true,
  imports: [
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
