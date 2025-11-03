import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatTableModule} from '@angular/material/table';
import {PlaceResponse} from '../../../place/data-access/place-response';
import {PlaceService} from '../../../place/data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {MatRipple} from "@angular/material/core";
import {SelectionPlaceService} from "../../../place/data-access/selection-place.service";
import {ButtonComponent} from "../../../shared/ui/button/ui/button/button.component";

@Component({
  selector: 'my-place',
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatRipple,
    ButtonComponent
  ],
  templateUrl: './my-places.component.html',
  styleUrl: './my-places.component.css'
})
export class MyPlacesComponent implements OnInit {

  public displayedColumns: string[] = ['name'];
  public placeResponse: PlaceResponse[] = [];
  public isLoading = true;

  private navigationService = inject(NavigationService);
  private selectionPlaceService = inject(SelectionPlaceService);
  private placeService = inject(PlaceService);

  ngOnInit(): void {
    this.placeService.getPlacesByPlaceOwner().subscribe({
      next: (places: PlaceResponse[]) => {
        this.placeResponse = places;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  editPlace(placeResponse: PlaceResponse): void {
    this.selectionPlaceService.setItem(placeResponse);
    const aliasName = placeResponse.aliasName;
    this.navigationService.navigate('/my-creations/places', aliasName);
  }

  goBack(): void {
    return this.navigationService.back();
  }

}
