import {ChangeDetectionStrategy, Component, Input, OnInit} from '@angular/core';
import {FormErrorComponent} from "../form-error/form-error.component";
import {FormGroup, ReactiveFormsModule} from "@angular/forms";
import {MatInputModule} from "@angular/material/input";
import {FormFieldModel} from "../../data-access/model/form-field.model";
import {IconComponent} from "../../../shared/ui/icon/icon.component";
import {MatIconButton} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'app-control-password',
  imports: [
    MatInputModule,
    ReactiveFormsModule,
    IconComponent,
    FormErrorComponent,
    MatIconButton,
    MatIconModule
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './control-password.component.html',
  styleUrl: './control-password.component.css'
})
export class ControlPasswordComponent implements OnInit {
  @Input() formGroup!: FormGroup;
  @Input() field!: FormFieldModel;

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
