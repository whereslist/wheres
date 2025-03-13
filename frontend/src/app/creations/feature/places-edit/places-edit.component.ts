import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MatCheckboxModule} from '@angular/material/checkbox';
import {MatSlideToggleModule} from '@angular/material/slide-toggle';
import {MatExpansionModule} from '@angular/material/expansion';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatIconModule} from '@angular/material/icon';
import {MatInputModule} from '@angular/material/input';
import {MatTableModule} from '@angular/material/table';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {SharedPlaceService} from 'src/app/shared/data-access/shared-place.service';
import {CategoryFormComponent} from 'src/app/categories/feature/category-form/category-form.component';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'places-edit',
  standalone: true,
  imports: [
    UpdateFormComponent,
    MatTableModule,
    MatExpansionModule,
    MatIconModule,
    MatButtonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatCheckboxModule,
    MatSlideToggleModule,
    RouterLink,
    CategoryFormComponent
  ],
  templateUrl: './places-edit.component.html',
  styleUrl: './places-edit.component.css'
})
export class PlacesEditComponent implements OnInit {
  formName!: FormGroup;
  formAlias!: FormGroup;
  formFilter!: FormGroup;
  formCategory!: FormGroup;
  categoryId!: number;
  placeResponse: PlaceResponse | null = null;
  private navigationService = inject(NavigationService);
  private placeService = inject(PlaceService);
  private sharedPlaceService = inject(SharedPlaceService);

  constructor(private route: ActivatedRoute, private formBuilder: NonNullableFormBuilder) {
    this.formName = this.formBuilder.group({
      name: ['', Validators.required]
    });
    this.formAlias = this.formBuilder.group({
      placeAlias: ['', Validators.required]
    });
    this.formFilter = this.formBuilder.group({
      isCommercial: [false],
      isMobile: [false],
      isNature: [false],
      isResidence: [false],
      isPublicSpace: [false]
    });
    this.formCategory = this.formBuilder.group({
      categoryId: [, [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.sharedPlaceService.place$.subscribe(place => {
      this.placeResponse = place;

      this.formName.patchValue({
        name: place?.name
      });
      this.formAlias.patchValue({
        placeAlias: place?.alias.aliasName
      });
      this.formFilter.patchValue({
        isCommercial: place?.commercial,
        isMobile: place?.mobile,
        isNature: place?.nature,
        isResidence: place?.residence,
        isPublicSpace: place?.publicSpace
      });
    });

    if (!this.placeResponse) {
      this.route.paramMap.subscribe(params => {
        const placeId = params.get('id');
        if (placeId) {
          this.placeService.findById(placeId).subscribe(place => {
            this.placeResponse = place;
            this.formName.patchValue({
              name: place.name
            });
            this.formAlias.patchValue({
              placeAlias: place?.alias.aliasName
            });
            this.formFilter.patchValue({
              isCommercial: place?.commercial,
              isMobile: place?.mobile,
              isNature: place?.nature,
              isResidence: place?.residence,
              isPublicSpace: place?.publicSpace
            });
            this.formCategory.patchValue({
              categoryId: place?.category.id
            });
          });
        } else {
          this.toGoBack();
        }
      });
    }
  }

  onCategoryChange(categoryId: number): void {
    this.categoryId = categoryId;
    this.formCategory.get('categoryId')!.setValue(categoryId);
  }

  onCategory(placeId: number) {
    if (!this.categoryId) {
      if (placeId) {
        this.placeService.getCategoryByPlaceId(placeId.toString())
          .subscribe(category => {
            this.categoryId = category.id
            this.formCategory.patchValue({
              categoryId: category.id
            });
          });
      }
    }
  }

  toGoBack(): void {
    return this.navigationService.back();
  }

}
