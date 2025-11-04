import {Component} from '@angular/core';
import {MatDividerModule} from "@angular/material/divider";
import {MatTabsModule} from "@angular/material/tabs";
import {CommonModule} from "@angular/common";

interface TabConfig {
  label: string;
  contentSelector: string;
}

@Component({
  selector: 'app-profile-body',
  imports: [
    CommonModule,
    MatTabsModule,
    MatDividerModule,
  ],
  templateUrl: './profile-body.component.html',
  styleUrl: './profile-body.component.css'
})
export class ProfileTabsComponent {
}
