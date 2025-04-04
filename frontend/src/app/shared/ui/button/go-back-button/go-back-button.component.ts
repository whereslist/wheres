import {Component, inject} from '@angular/core';
import {NavigationService} from "../../../data-access/navigation.service";
import {MatIconButton} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'go-back-button',
  standalone: true,
  imports: [
    MatIconButton,
    MatIconModule
  ],
  templateUrl: './go-back-button.component.html',
  styleUrl: './go-back-button.component.css'
})
export class GoBackButtonComponent {

  private navigationService = inject(NavigationService);

  toGoBack(): void {
    return this.navigationService.back();
  }
}
