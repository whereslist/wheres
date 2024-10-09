import {Component, inject, OnInit} from '@angular/core';
import {FormGroup, NonNullableFormBuilder, Validators} from '@angular/forms';
import {Title} from '@angular/platform-browser';
import {ActivatedRoute} from '@angular/router';
import {PlaceService} from '../../../places/data-access/place.service';
import {PlaceResponse} from '../../../places/data-access/place-response';
import {NavigationService} from "../../../shared/data-access/navigation.service";
import {Location} from "@angular/common";

@Component({
  selector: 'place-profile',
  standalone: true,
  imports: [],
  templateUrl: './place-profile.component.html',
  styleUrl: './place-profile.component.css'
})
export class PlaceProfileComponent implements OnInit {

  private placeService = inject(PlaceService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);
  private locationService = inject(Location);

  place!: PlaceResponse;
  form!: FormGroup;
  aliasName: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private formBuilder: NonNullableFormBuilder) {

    this.form = this.formBuilder.group({
      id: ['', Validators.required],
      name: ['', Validators.required],
      aliasName: ['', Validators.required],
    })

  }

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const aliasName = params['aliasName'];

      this.placeService.findByAliasName(aliasName).subscribe({
        next: data => {
          this.place = data;
          this.titleService.setTitle(`${this.place.name} (&${this.place.alias.aliasName}) / Wheres`);

          this.form.patchValue({
            id: data.id,
            name: data.name,
            aliasName: data.aliasName,
          });
        },
        error: error => this.navigationService.navigate('/page-not-found')
      });
    });
  }
}
