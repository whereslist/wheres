import {Component, Input} from '@angular/core';
import {CreateUpdateFormComponent} from "../../create-update-form/create-update-form.component";
import {FormField} from "../../../data-access/model/form-field";
import {Observable} from "rxjs";

@Component({
  selector: 'simple-form',
  standalone: true,
  imports: [
    CreateUpdateFormComponent
  ],
  templateUrl: './simple-form.component.html',
  styleUrl: './simple-form.component.css'
})
export class SimpleFormComponent {
  @Input() fields!: FormField | FormField[];
  @Input() saveData!: (data: any) => Observable<any>;
  @Input() initialData?: any;
}
