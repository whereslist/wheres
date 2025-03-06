import {Component, inject, Input} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'follow-button',
  standalone: true,
  imports: [
    MatButtonModule,
  ],
  templateUrl: './follow-button.component.html',
  styleUrl: './follow-button.component.css'
})
export class FollowButtonComponent {

  @Input() isCurrentUser: boolean = false;

  private navigationService = inject(NavigationService);

  navigateToSettings() {
    this.navigationService.navigate('/settings/my-profile');
  }
}
