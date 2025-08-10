import {CommonModule} from '@angular/common';
import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {RouterLink, RouterModule} from '@angular/router';
import {Role} from "../../../account/data-access/model/role";
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {SharedRoleService} from "../../../account/data-access/shared-role.service";
import {combineLatest, Observable} from "rxjs";

@Component({
    selector: 'creation-detail',
    imports: [
        MatButtonModule,
        MatCardModule,
        RouterLink,
        CommonModule,
        RouterModule,
    ],
    templateUrl: './creation-detail.component.html',
    styleUrl: './creation-detail.component.css'
})
export class CreationDetailComponent implements OnInit {

  private sharedRoleService = inject(SharedRoleService);
  private navigationService = inject(NavigationService);

  hasRolePlaceOwner$!: Observable<boolean>;
  hasRoleEventOwner$!: Observable<boolean>;
  isCreations: boolean = false;

  ngOnInit(): void {
    this.hasRolePlaceOwner$ = this.sharedRoleService.hasRole(Role.ROLE_PLACE_OWNER);
    this.hasRoleEventOwner$ = this.sharedRoleService.hasRole(Role.ROLE_EVENT_OWNER);
    combineLatest([this.hasRolePlaceOwner$, this.hasRoleEventOwner$]).subscribe(
      ([hasPlaceOwner, hasEventOwner]) => {
        this.isCreations = hasPlaceOwner || hasEventOwner;
      }
    );
  }

  navigateToCreate() {
    this.navigationService.navigate('/create');
  }

}
