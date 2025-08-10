import {Component} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {ReusableFormComponent} from "../../../form/feature/reusable-form/reusable-form.component";
import {GoBackButtonComponent} from "../../../shared/ui/button/go-back-button/go-back-button.component";
import {BaseFormPageComponent} from "../base-form-page/base-form.component";

@Component({
    selector: 'app-accordion-details-page-template',
    imports: [
        MatExpansionModule,
        ReusableFormComponent,
        GoBackButtonComponent
    ],
    templateUrl: './accordion-details-page-template.component.html',
    styleUrl: './accordion-details-page-template.component.css'
})
export class AccordionDetailsPageTemplateComponent extends BaseFormPageComponent {

  protected readonly Array = Array;
}
