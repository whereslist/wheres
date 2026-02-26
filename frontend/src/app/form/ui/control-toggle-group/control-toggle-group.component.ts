import { Component, Input, OnInit } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { CommonModule } from '@angular/common';
import { FormFieldModel } from '../../data-access/model/form-field.model';
import { MatFormFieldModule } from "@angular/material/form-field";
import { MatIconModule } from "@angular/material/icon";

@Component({
  selector: 'app-control-toggle-group',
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
export class ControlToggleGroupComponent implements OnInit {
  @Input() form!: FormGroup;
  @Input() field!: FormFieldModel;

  ngOnInit(): void {
    if (!this.field.enableWhen) return;

    const { field: depFieldName, value: depValue } = this.field.enableWhen;
    const depCtrl = this.form.get(depFieldName);
    const myCtrl = this.form.get(this.field.name);
    if (!depCtrl || !myCtrl) return;

    if (depCtrl.value === depValue) {
      myCtrl.enable({ emitEvent: false });
    } else {
      myCtrl.disable({ emitEvent: false });
    }

    depCtrl.valueChanges.subscribe(val => {
      if (val === depValue) {
        myCtrl.enable({ emitEvent: false });
      } else {
        myCtrl.setValue(this.field.defaultValue ?? null, { emitEvent: false });
        myCtrl.disable({ emitEvent: false });
      }
    });
  }
}