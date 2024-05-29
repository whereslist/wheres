import { Component, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { StateResponse } from '../../data-access/state-response';
import { Observable, map, startWith } from 'rxjs';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { StateService } from '../../data-access/state.service';
import { AsyncPipe } from '@angular/common';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

@Component({
  selector: 'state-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    AsyncPipe
  ],
  templateUrl: './state-form.component.html',
  styleUrl: './state-form.component.css'
})
export class StateFormComponent implements OnInit {
  @Output() stateIdSelected = new EventEmitter<number>();
  stateForm!: FormGroup;
  filteredStates: Observable<StateResponse[]> = new Observable<StateResponse[]>();
  cities: StateResponse[] = [];
  private stateService = inject(StateService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.stateService.listByCountry(1).subscribe(data => {
      this.cities = data;
    });

    this.stateForm = this.formBuilder.group({
      state: ['', [Validators.required]],
      stateId: []
    })

    this.filteredStates = this.stateForm.controls['state'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  private _filter(value: string): StateResponse[] {

    const filterValue = value.toLowerCase();

    return this.cities.filter(state => state['name'].toLowerCase().includes(filterValue));
  }

  displayState(data: StateResponse): string {
    return data && data.name ? data.name : '';
  }

  onStateSelected(event: any): void {
    const state = event.option.value;
    this.stateForm.get('countryId')!.setValue(state.id);
    this.stateIdSelected.emit(state.id);
  }

}