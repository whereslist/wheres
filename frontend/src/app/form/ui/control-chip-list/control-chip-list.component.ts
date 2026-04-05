import { Component, Input, OnInit } from '@angular/core';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatChipsModule, MatChipInputEvent } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { COMMA, ENTER } from '@angular/cdk/keycodes';
import { FormFieldModel } from '../../data-access/model/form-field.model';

@Component({
  selector: 'app-control-chip-list',
  imports: [
    ReactiveFormsModule,
    MatChipsModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './control-chip-list.component.html',
  styleUrls: ['./control-chip-list.component.css']
})
export class ControlChipListComponent implements OnInit {
  @Input() form!: FormGroup;
  @Input() field!: FormFieldModel;

  readonly separatorKeysCodes = [ENTER, COMMA] as const;
  chips: string[] = [];

  get maxItems(): number | null {
    return typeof this.field.maxItems === 'number' && this.field.maxItems > 0
      ? this.field.maxItems
      : null;
  }

  get hasReachedMaxItems(): boolean {
    return this.maxItems !== null && this.chips.length >= this.maxItems;
  }

  ngOnInit(): void {
    const val = this.form.get(this.field.name)?.value;
    this.chips = Array.isArray(val) ? [...val] : [];
  }

  add(event: MatChipInputEvent): void {
    const value = (event.value || '').trim();
    if (this.hasReachedMaxItems) {
      event.chipInput?.clear();
      return;
    }

    if (value && !this.chips.includes(value)) {
      this.chips = [...this.chips, value];
      this.form.get(this.field.name)?.setValue(this.chips);
      this.form.get(this.field.name)?.markAsDirty();
    }
    event.chipInput?.clear();
  }

  remove(chip: string): void {
    this.chips = this.chips.filter(c => c !== chip);
    this.form.get(this.field.name)?.setValue(this.chips);
    this.form.get(this.field.name)?.markAsDirty();
  }
}