import {Component, Input, OnInit} from '@angular/core';
import {FormErrorComponent} from "../form-error/form-error.component";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatIconModule} from "@angular/material/icon";
import {MatIconButton} from "@angular/material/button";
import {MatInputModule} from "@angular/material/input";
import {FormField} from "../../data-access/model/form-field";

@Component({
    selector: 'app-control-password',
    imports: [
        MatInputModule,
        ReactiveFormsModule,
        MatIconModule,
        FormErrorComponent,
        MatIconButton
    ],
    templateUrl: './control-password.component.html',
    styleUrl: './control-password.component.css'
})
export class ControlPasswordComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormField;

  public hide = true;
  public autocomplete: string = "";

  ngOnInit() {
    this.autocomplete = "new-" + this.field.name;
  }

  toggleVisibility(event: Event) {
    event.preventDefault();
    event.stopPropagation();
    this.hide = !this.hide;
  }
}
