import {Component, Input} from '@angular/core';
import {PageConfig} from "../../data-access/model/page-config";
import {GoBackButtonComponent} from "../../../shared/ui/button/go-back-button/go-back-button.component";
import {FormConfig} from "../../../form/data-access/model/form-config";
import {
  ReusableFormComponent
} from "../../../form/feature/reusable-form/reusable-form.component";

@Component({
  selector: 'details-page-template',
  standalone: true,
  imports: [
    GoBackButtonComponent,
    ReusableFormComponent
  ],
  templateUrl: './details-page-template.component.html',
  styleUrl: './details-page-template.component.css'
})
export class DetailsPageTemplateComponent {
  @Input() pageConfig!: PageConfig;
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
}
