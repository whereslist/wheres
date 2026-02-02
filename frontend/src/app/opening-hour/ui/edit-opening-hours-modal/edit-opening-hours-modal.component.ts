import {ChangeDetectionStrategy, Component, Inject} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from "@angular/material/dialog";
import {MatIconModule} from "@angular/material/icon";
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatSelectModule} from '@angular/material/select';
import {CommonModule} from '@angular/common';

export interface OpeningHourEntry {
  dayOfWeek: number;
  openingTime: string;
  closingTime: string;
}

@Component({
  selector: 'app-edit-opening-hours-modal',
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    ModalLayoutComponent,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule
  ],
  templateUrl: './edit-opening-hours-modal.component.html',
  styleUrl: './edit-opening-hours-modal.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EditOpeningHoursModalComponent {
  openingHours: OpeningHourEntry[] = [];
  addForm: FormGroup;

  dayNames = [
    {value: 1, label: 'Domingo'},
    {value: 2, label: 'Segunda-feira'},
    {value: 3, label: 'Terça-feira'},
    {value: 4, label: 'Quarta-feira'},
    {value: 5, label: 'Quinta-feira'},
    {value: 6, label: 'Sexta-feira'},
    {value: 7, label: 'Sábado'}
  ];

  constructor(
    @Inject(MAT_DIALOG_DATA) public data: { openingHoursByDay: Record<number, unknown[]> },
    private dialogRef: MatDialogRef<EditOpeningHoursModalComponent>,
    private fb: FormBuilder
  ) {
    // Convert openingHoursByDay map to array
    if (data.openingHoursByDay) {
      for (const [day, hours] of Object.entries(data.openingHoursByDay)) {
        const dayNumber = parseInt(day, 10);
        for (const hour of hours as unknown[]) {
          const h = hour as { openingTime: string; closingTime: string };
          this.openingHours.push({
            dayOfWeek: dayNumber,
            openingTime: h.openingTime || '',
            closingTime: h.closingTime || ''
          });
        }
      }
    }

    this.addForm = this.fb.group({
      dayOfWeek: [1, Validators.required],
      openingTime: ['', Validators.required],
      closingTime: ['', Validators.required]
    });
  }

  getDayName(dayOfWeek: number): string {
    const day = this.dayNames.find(d => d.value === dayOfWeek);
    return day?.label || `Dia ${dayOfWeek}`;
  }

  addHour(): void {
    if (this.addForm.valid) {
      const value = this.addForm.value;
      this.openingHours.push({
        dayOfWeek: value.dayOfWeek,
        openingTime: value.openingTime,
        closingTime: value.closingTime
      });
      this.addForm.reset({dayOfWeek: 1, openingTime: '', closingTime: ''});
    }
  }

  removeHour(index: number): void {
    this.openingHours.splice(index, 1);
  }

  save(): void {
    this.dialogRef.close(this.openingHours);
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
