import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {TranslateModule} from '@ngx-translate/core';

@Component({
  selector: 'opening-hour-form',
  imports: [
    MatButtonModule,
    MatInputModule,
    MatCheckboxModule,
    MatFormFieldModule,
    ReactiveFormsModule,
    TranslateModule
  ],
  templateUrl: './opening-hour-form.component.html',
  styleUrl: './opening-hour-form.component.css'
})
export class OpeningHourFormComponent implements OnInit {

  @Output() openingHourSubmit = new EventEmitter<FormGroup>();
  @Input() dayOfWeek!: number;

  openingHourForm!: FormGroup;

  constructor(private formBuilder: FormBuilder) {
  }

  ngOnInit(): void {
    this.openingHourForm = this.formBuilder.group(
      {
        dayOfWeek: [this.dayOfWeek, Validators.required],
        openingTime: ['', Validators.required],
        closingTime: ['', Validators.required]
      }
    );

    this.openingHourForm.valueChanges.subscribe(
      () => {
        if (this.openingHourForm.valid) {
          this.openingHourSubmit.emit(this.openingHourForm);
        }
      }
    );
  }

}
