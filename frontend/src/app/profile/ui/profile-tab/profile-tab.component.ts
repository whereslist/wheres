import {Component, Input} from '@angular/core';
import {MatDividerModule} from "@angular/material/divider";
import {MatTabsModule} from "@angular/material/tabs";
import {CommonModule} from "@angular/common";
import {ProfilePostListComponent} from "../../feature/profile-post-list/profile-post-list.component";
import {Observable} from "rxjs";

interface TabConfig {
  label: string;
  contentSelector: string;
}

@Component({
  selector: 'profile-tab',
  standalone: true,
  imports: [
    CommonModule,
    MatTabsModule,
    MatDividerModule,
    ProfilePostListComponent
  ],
  templateUrl: './profile-tab.component.html',
  styleUrl: './profile-tab.component.css'
})
export class ProfileTabsComponent {
  @Input() fetchData!: {
    getPosts: (aliasName: string) => Observable<any> | null;
    getResponses: (aliasName: string) => Observable<any> | null;
    getShared: (aliasName: string) => Observable<any> | null;
  };
}
