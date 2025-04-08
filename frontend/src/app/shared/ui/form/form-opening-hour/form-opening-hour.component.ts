import {Component} from '@angular/core';
import {MatCheckboxModule} from "@angular/material/checkbox";
import {FormBuilder, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {OpeningHourFormComponent} from "../../../../opening-hour/ui/opening-hour-form/opening-hour-form.component";
import {MatFormField, MatLabel} from "@angular/material/form-field";
import {MatInput} from "@angular/material/input";

@Component({
  selector: 'app-form-opening-hour',
  standalone: true,
  imports: [
    MatCheckboxModule,
    ReactiveFormsModule,
    OpeningHourFormComponent,
    MatFormField,
    MatInput,
    MatLabel
  ],
  templateUrl: './form-opening-hour.component.html',
  styleUrl: './form-opening-hour.component.css'
})
export class FormOpeningHourComponent {

  public closedDaysForm!: FormGroup;
  public days = ['sunday', 'monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday'];
  public dayLabels: { [key: string]: string } = {
    sunday: 'Domingo',
    monday: 'Segunda',
    tuesday: 'Terça',
    wednesday: 'Quarta',
    thursday: 'Quinta',
    friday: 'Sexta',
    saturday: 'Sábado'
  };

  constructor(private formBuilder: FormBuilder) {
    this.closedDaysForm = this.formBuilder.group({
      sunday: false,
      monday: false,
      tuesday: false,
      wednesday: false,
      thursday: false,
      friday: false,
      saturday: false
    });
  }

}
