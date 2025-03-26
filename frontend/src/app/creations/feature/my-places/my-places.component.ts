import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatTableModule} from '@angular/material/table';
import {RouterLink} from '@angular/router';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {GoBackButtonComponent} from "../../../shared/ui/go-back-button/go-back-button.component";
import {MatRipple} from "@angular/material/core";
import {SelectionPlaceService} from "../../../places/data-access/selection-place.service";

@Component({
  selector: 'my-places',
  standalone: true,
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    RouterLink,
    GoBackButtonComponent,
    MatRipple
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
        console.log('this.placeResponse', this.placeResponse);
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

}
