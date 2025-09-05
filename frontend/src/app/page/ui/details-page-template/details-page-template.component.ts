import {Component, inject} from '@angular/core';
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {ReactiveFormsModule} from "@angular/forms";
import {MatButton} from "@angular/material/button";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";
import {ButtonComponent} from "../../../button/ui/button/button.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'details-page-template',
  imports: [
    ReusableFormComponent,
    ReactiveFormsModule,
    MatButton,
    ButtonComponent
  ],
  templateUrl: './details-page-template.component.html',
  styleUrl: './details-page-template.component.css'
})
export class DetailsPageTemplateComponent extends BaseFormPageComponent {

  private navigationService: NavigationService = inject(NavigationService);

  goBack(): void {
    return this.navigationService.back();
  }
}
