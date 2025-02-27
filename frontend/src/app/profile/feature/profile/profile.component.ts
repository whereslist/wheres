import {Component, inject, Input, OnInit} from '@angular/core';
import {MatIconModule} from "@angular/material/icon";
import {CommonModule, Location} from "@angular/common";
import {MatButtonModule} from "@angular/material/button";
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {ProfilePanelsComponent} from "../../ui/profile-panel/profile-panel.component";
import {ProfileTabsComponent} from "../../ui/profile-tab/profile-tab.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {Title} from "@angular/platform-browser";
import {ActivatedRoute} from "@angular/router";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileConfig} from "../../data-access/profile-config";
import {Panel} from "../../data-access/profile-panel.enum";

@Component({
  selector: 'profile',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatIconModule,
    AvatarComponent,
    ProfilePanelsComponent,
    ProfileTabsComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {

  @Input() fetchData!: ProfileData;
  @Input() config!: ProfileConfig;

  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private locationService = inject(Location);

  public data: any;

  constructor(
    private route: ActivatedRoute) {
  }

  activePanel: Panel | null = null;

  ngOnInit(): void {
    this.route.url.subscribe(urlSegments => {
      const path = urlSegments.map(segment => segment.path).join('/');
      if (path === 'profile') {
        this.handleLoadCurrent();
      } else {
        this.route.params.subscribe(params => {
          const aliasName = params['aliasName'];
          if (aliasName) {
            this.handleLoadByAliasName(aliasName);
          }
        });
      }
    });
  }

  private handleLoadCurrent(): void {
    if (this.fetchData.getCurrent) {
      this.fetchData.getCurrent().subscribe({
        next: data => {
          this.handleData(data);
          this.locationService.replaceState(`/${this.data.aliasName}`);
        },
        error: () => this.handleError()
      });
    }
  }

  private handleLoadByAliasName(aliasName: string): void {
    this.fetchData.loadByAliasName(aliasName).subscribe({
      next: data => this.handleData(data),
      error: () => this.handleError()
    });
  }

  private handleData(data: any): void {
    this.data = data;
    this.titleService.setTitle(`${this.data.name} (&${this.data.aliasName}) ~ Wheres`);
  }

  private handleError(): void {
    this.navigationService.navigate('/page-not-found');
  }

  onPanelSelected(panel: Panel) {
    this.activePanel = this.activePanel === panel ? null : panel;
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
