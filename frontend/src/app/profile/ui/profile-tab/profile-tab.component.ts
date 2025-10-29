import {Component} from '@angular/core';
import {MatDividerModule} from "@angular/material/divider";
import {MatTabsModule} from "@angular/material/tabs";
import {CommonModule} from "@angular/common";

interface TabConfig {
  label: string;
  contentSelector: string;
}

@Component({
  selector: 'app-profile-tab',
  imports: [
    CommonModule,
    MatTabsModule,
    MatDividerModule,
  ],
  templateUrl: './profile-tab.component.html',
  styleUrl: './profile-tab.component.css'
})
export class ProfileTabsComponent {
}
