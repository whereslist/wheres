import {Component, inject, Input, OnInit} from '@angular/core';
import {MatIconModule} from "@angular/material/icon";
import {CommonModule, Location} from "@angular/common";
import {MatButtonModule} from "@angular/material/button";
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {ProfilePanelsComponent} from "../../ui/profile-panel/profile-panel.component";
import {ProfileTabsComponent} from "../../ui/profile-tab/profile-tab.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {Observable} from "rxjs";
import {Title} from "@angular/platform-browser";
import {ActivatedRoute} from "@angular/router";

interface ProfileConfig {
  panels?: string[];
  showTabs?: boolean;
  extraHeaderContent?: any;
  showBackButton?: boolean;
  showFollowButton?: boolean;
}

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

  @Input() fetchData?: () => Observable<any>;
  @Input() loadByAliasName?: (aliasName: string) => Observable<any>;

  @Input() config: ProfileConfig = {
    showBackButton: true,
    showFollowButton: true,
    showTabs: true,
    panels: []
  };

  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private locationService = inject(Location);

  public data: any;

  constructor(
    private route: ActivatedRoute) {
  }

  activePanel: string | null = null;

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
    if (this.fetchData) {
      this.fetchData().subscribe({
        next: data => {
          this.handleData(data);
          this.locationService.replaceState(`/${this.data.aliasName}`);
        },
        error: () => this.handleError()
      });
    }
  }

  private handleLoadByAliasName(aliasName: string): void {
    if (this.loadByAliasName) {
      this.loadByAliasName(aliasName).subscribe({
        next: data => this.handleData(data),
        error: () => this.handleError()
      });
    }
  }

  private handleData(data: any): void {
    this.data = data;
    this.titleService.setTitle(`${this.data.name} (&${this.data.aliasName}) / Wheres`);
  }

  private handleError(): void {
    this.navigationService.navigate('/page-not-found');
  }

  onPanelSelected(panel: string) {
    this.activePanel = this.activePanel === panel ? null : panel;
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
