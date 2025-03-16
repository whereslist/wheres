import {Component, Input} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {FormConfig} from "../../data-access/model/form-config";
import {DynamicFormComponent} from "../form/dynamic-form/dynamic-form.component";

@Component({
  selector: 'accordion-form',
  standalone: true,
  imports: [
    MatExpansionModule,
    DynamicFormComponent
  ],
  templateUrl: './accordion-form.component.html',
  styleUrl: './accordion-form.component.css'
})
export class AccordionFormComponent {
  @Input() formConfig!: FormConfig;
  @Input() initialData?: any;
}
