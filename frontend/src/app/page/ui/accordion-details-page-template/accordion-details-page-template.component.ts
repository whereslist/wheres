import {Component, inject} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";
import {ButtonComponent} from "../../../button/ui/button/button.component";
import {NavigationService} from "../../../shared/data-access/navigation.service";

@Component({
  selector: 'app-accordion-details-page-template',
  imports: [
    MatExpansionModule,
    ReusableFormComponent,
    ButtonComponent
  ],
  templateUrl: './accordion-details-page-template.component.html',
  styleUrl: './accordion-details-page-template.component.css'
})
export class AccordionDetailsPageTemplateComponent extends BaseFormPageComponent {

  protected readonly Array = Array;

  private navigationService: NavigationService = inject(NavigationService);

  goBack(): void {
    return this.navigationService.back();
  }
}
