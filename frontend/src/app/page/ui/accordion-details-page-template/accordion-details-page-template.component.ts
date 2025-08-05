import {Component, Input} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {
  ReusableFormComponent
} from "../../../form/feature/reusable-form/reusable-form.component";
import {FormField} from "../../../form/data-access/model/form-field";
import {Observable} from "rxjs";
import {GoBackButtonComponent} from "../../../shared/ui/button/go-back-button/go-back-button.component";
import {PageConfig} from "../../data-access/model/page-config";
import {FormConfig} from "../../../form/data-access/model/form-config";

@Component({
  selector: 'app-accordion-details-page-template',
  standalone: true,
  imports: [
    MatExpansionModule,
    ReusableFormComponent,
    GoBackButtonComponent
  ],
  templateUrl: './accordion-details-page-template.component.html',
  styleUrl: './accordion-details-page-template.component.css'
})
export class AccordionDetailsPageTemplateComponent {
  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
  protected readonly Array = Array;
}
