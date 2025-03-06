import {Component, OnInit, inject} from '@angular/core';
import {FormControl, FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatRadioModule} from '@angular/material/radio';
import {MatSelectModule} from '@angular/material/select';
import {Router, RouterLink} from '@angular/router';
import {AsyncPipe} from '@angular/common';
import {MatAutocompleteModule} from '@angular/material/autocomplete';
import {OpeningHourFormComponent} from 'src/app/opening-hour/ui/opening-hour-form/opening-hour-form.component';
import {
  WeeklyOpeningHourComponent
} from 'src/app/opening-hour/feature/weekly-opening-hour/weekly-opening-hour.component';
import {WheresLogoComponent} from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import {OpeningHourRequest} from 'src/app/opening-hour/data-access/model/opening-hour-request';
import {ClosedDayRequest} from 'src/app/opening-hour/data-access/model/closed-day-request';
import {PlaceRequest} from '../../data-access/place-request';
import {PlaceService} from '../../data-access/place.service';
import {AddressFormComponent} from 'src/app/addresses/feature/address-form/address-form.component';
import {AddressRequest} from 'src/app/addresses/data-access/model/address-request';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {CategoryFormComponent} from "../../../categories/feature/category-form/category-form.component";
import {MatSnackBar} from '@angular/material/snack-bar';
import {GoBackButtonComponent} from "../../../shared/ui/go-back-button/go-back-button.component";

@Component({
  selector: 'new-place',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatSelectModule,
    MatCardModule,
    ReactiveFormsModule,
    MatAutocompleteModule,
    MatFormFieldModule,
    MatRadioModule,
    MatCheckboxModule,
    WheresLogoComponent,
    CategoryFormComponent,
    OpeningHourFormComponent,
    WeeklyOpeningHourComponent,
    AddressFormComponent,
    RouterLink,
    AsyncPipe,
    CategoryFormComponent,
    GoBackButtonComponent
  ],
  templateUrl: './new-place.component.html',
  styleUrl: './new-place.component.css'
})
export class NewPlaceComponent implements OnInit {

  address!: AddressRequest;
  openingHours: OpeningHourRequest[] = [];
  closedDays: ClosedDayRequest[] = [];
  categoryId!: number;
  noPhoneControl: FormControl = new FormControl(false);
  newPlaceForm!: FormGroup;

  private placeService = inject(PlaceService);
  private navigationService = inject(NavigationService);
  private _snackBar = inject(MatSnackBar);

  currentPageIndex: number = 0;
  pages: string[] = ['Cadastrar um lugar', 'Telefone e informações', 'Endereço', 'Horário de funcionamento'];

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder) {
  }

  ngOnInit(): void {
    this.newPlaceForm = this.formBuilder.group({
      agrees: [false, [Validators.requiredTrue]],
      placeAlias: ['', [Validators.required]],
      name: ['', [Validators.required]],
      address: [],
      countryCode: [],
      phoneNumber: [],
      categoryId: [, [Validators.required]],
      openingHours: [[]],
      closedDays: [[]],
      isCommercial: [false],
      isMobile: [false],
      isNature: [false],
      isResidence: [false],
      isPublicSpace: [false]
    });

  }

  onCategoryChange(categoryId: number): void {
    this.categoryId = categoryId;
    console.log(categoryId);
    this.newPlaceForm.get('categoryId')!.setValue(categoryId);
  }

  onAddressChange(address: AddressRequest): void {
    this.newPlaceForm.get('address')?.setValue(address);
    this.address = address;
    console.log(address)
  }

  onWeeklyOpeningHoursSubmit(openingHours: OpeningHourRequest[]) {
    this.newPlaceForm.patchValue({
      openingHours: openingHours
    });
  }

  onClosedDaysSubmit(closedDays: ClosedDayRequest[]) {
    this.newPlaceForm.patchValue({
      closedDays: closedDays
    });
  }

  onNoPhoneCheckChange() {
    if (this.noPhoneControl.value) {
      this.newPlaceForm.get('phoneNumber')?.reset();
    }
  }

  onSubmit(): void {
    this.placeService.create(this.newPlaceForm.value as PlaceRequest).subscribe(
      {
        next: () => {
          this._snackBar.open('Lugar criado com sucesso!', 'Ok');
          this.navigationService.navigate('/my-creations');
        },
        error: (error) => {
          this._snackBar.open('Falha ao criar um lugar.', 'Fechar');
        }
      }
    );
  }

  goToPage(index: number) {
    if (index >= 0 && index < this.pages.length) {
      this.currentPageIndex = index;
    } else {
      this.toGoBack();
    }
  }

  goToNextPage() {
    this.goToPage(this.currentPageIndex + 1);
  }

  goToPreviousPage() {
    this.goToPage(this.currentPageIndex - 1);
  }

  toGoBack(): void {
    return this.navigationService.back();
  }
}
