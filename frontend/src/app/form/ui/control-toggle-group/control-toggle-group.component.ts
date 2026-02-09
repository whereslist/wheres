import { Component, Input } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { CommonModule } from '@angular/common';
import { FormFieldModel } from '../../data-access/model/form-field.model';
import {MatFormFieldModule} from "@angular/material/form-field";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'app-control-toggle-group',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatButtonToggleModule,
    MatFormFieldModule,
    MatIconModule
  ],
  templateUrl: './control-toggle-group.component.html',
  styleUrls: ['./control-toggle-group.component.css']
})
export class ControlToggleGroupComponent {
  @Input() form!: FormGroup;
  @Input() field!: FormFieldModel;
}