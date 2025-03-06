import {Component, inject, OnInit} from '@angular/core';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {MatTableModule} from '@angular/material/table';
import {RouterLink} from '@angular/router';
import {PlaceResponse} from 'src/app/places/data-access/place-response';
import {PlaceService} from 'src/app/places/data-access/place.service';
import {NavigationService} from 'src/app/shared/data-access/navigation.service';
import {SharedPlaceService} from 'src/app/shared/data-access/shared-place.service';
import {GoBackButtonComponent} from "../../../shared/ui/go-back-button/go-back-button.component";

@Component({
  selector: 'my-places',
  standalone: true,
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    RouterLink,
    GoBackButtonComponent
  ],
  templateUrl: './my-places.component.html',
  styleUrl: './my-places.component.css'
})
export class MyPlacesComponent implements OnInit {
  displayedColumns: string[] = ['name'];
  placeResponse: PlaceResponse[] = [];
  isLoading = true;
  private navigationService = inject(NavigationService);
  private sharedPlaceService = inject(SharedPlaceService);
  private placeService = inject(PlaceService);

  constructor() {
  }

  ngOnInit(): void {
    this.placeService.getPlacesByPlaceOwner().subscribe({
      next: (places: PlaceResponse[]) => {
        this.placeResponse = places;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error fetching places:', err);
        this.isLoading = false;
      }
    });
  }

  editPlace(placeResponse: PlaceResponse): void {
    this.sharedPlaceService.setPlace(placeResponse);
    this.navigationService.navigate('/my-creations/places', placeResponse.id);
  }

}
