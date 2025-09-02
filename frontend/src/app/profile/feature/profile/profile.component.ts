import {Component, inject, Input, OnInit} from '@angular/core';
import {CommonModule, Location} from "@angular/common";
import {AvatarComponent} from "../../../core/ui/avatar/avatar.component";
import {ProfilePanelsComponent} from "../../ui/profile-panel/profile-panel.component";
import {ProfileTabsComponent} from "../../ui/profile-tab/profile-tab.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {Title} from "@angular/platform-browser";
import {ActivatedRoute} from "@angular/router";
import {ProfileData} from "../../data-access/profile-data";
import {ProfileConfig} from "../../data-access/profile-config";
import {Panel} from "../../data-access/profile-panel.enum";
import {IsOpenComponent} from "../../../opening-hour/ui/is-open/is-open.component";
import {GoBackButtonComponent} from "../../../button/ui/go-back-button/go-back-button.component";
import {SharedAccountService} from "../../../account/data-access/shared-account.service";
import {ButtonComponent} from "../../../button/ui/button/button.component";

@Component({
  selector: 'app-profile',
  imports: [
    CommonModule,
    IsOpenComponent,
    AvatarComponent,
    ProfilePanelsComponent,
    ProfileTabsComponent,
    GoBackButtonComponent,
    ButtonComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit {

  @Input() fetchData!: ProfileData;
  @Input() config!: ProfileConfig;

  private sharedAccountService = inject(SharedAccountService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private locationService = inject(Location);

  public isCurrentUser: boolean = false;
  public data: any;
  public activePanel: Panel | null = null;
  public followButtonText: string = '';
  public followButtonAction!: () => void;

  constructor(
    private route: ActivatedRoute) {
  }

  ngOnInit(): void {
    this.route.url.subscribe(urlSegments => {
      const path = urlSegments.map(segment => segment.path).join('/');
      if (path === 'profile') {
        this.handleLoadCurrent();
        this.isCurrentUser = true;
      } else {
        this.route.params.subscribe(params => {
          const aliasName = params['aliasName'];
          if (aliasName) {
            this.handleLoadByAliasName(aliasName);
            this.sharedAccountService.user$.subscribe(user => {
              if (user) {
                this.isCurrentUser = user.user.aliasName === aliasName;
              }
            });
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

  private setupFollowButton(): void {
    if (this.isCurrentUser) {
      this.followButtonText = 'Editar';
      this.followButtonAction = () => this.navigationService.navigate('/settings/my-profile');
    } else {
      this.followButtonText = 'Seguir';
      this.followButtonAction = () => this.performFollowAction();
    }
  }

  private performFollowAction(): void {
    console.log('Lógica para seguir o usuário executada!');
  }


  private handleData(data: any): void {
    this.data = data;
    this.titleService.setTitle(`${this.data.profile.name} (&${this.data.aliasName}) ~ Wheres`);
    this.setupFollowButton();
  }

  private handleError(): void {
    this.navigationService.navigate('/page-not-found');
  }

  onPanelSelected(panel: Panel) {
    this.activePanel = this.activePanel === panel ? null : panel;
  }

}
