import { AsyncPipe } from '@angular/common';
import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, inject } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { CityResponse } from '../../data-access/city-response';
import { Observable, map, startWith } from 'rxjs';
import { CityService } from '../../data-access/city.service';

@Component({
    selector: 'city-form',
    imports: [
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatAutocompleteModule,
        AsyncPipe
    ],
    templateUrl: './city-form.component.html',
    styleUrl: './city-form.component.css'
})
export class CityFormComponent implements OnInit, OnChanges {
  @Output() cityIdSubmit= new EventEmitter<number>();
  @Input() stateId!: number;
  cityForm!: FormGroup;
  filteredCities: Observable<CityResponse[]> = new Observable<CityResponse[]>();
  cities: CityResponse[] = [];
  private cityService = inject(CityService);

  constructor(private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.cityForm = this.formBuilder.group({
      city: [{ value: '', disabled: true }, Validators.required],
      cityId: []
    });

    this.filteredCities = this.cityForm.controls['city'].valueChanges.pipe(
      startWith(''),
      map(value => this._filter(value.name || ''))
    );
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (!this.cityForm) {
      return;
    }
    if (changes['stateId']) {
      if (this.stateId) {
        this.cityService.listByState(this.stateId).subscribe(data => {
          this.cities = data;
          this.cityForm.get('city')?.enable();
        });
      } else {
        this.cityForm.get('city')?.disable();
        this.cities = [];
      }
    }
  }

  private _filter(value: string): CityResponse[] {

    const filterValue = value.toLowerCase();

    return this.cities.filter(city => city['name'].toLowerCase().includes(filterValue));
  }

  displayCity(data: CityResponse): string {
    return data && data.name ? data.name : '';
  }

  onCitySubmit(event: any): void {
    const city = event.option.value;
    this.cityForm.get('cityId')!.setValue(city.id);
    this.cityIdSubmit.emit(city.id);
  }

}