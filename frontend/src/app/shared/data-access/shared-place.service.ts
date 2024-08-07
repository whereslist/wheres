import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { PlaceResponse } from 'src/app/places/data-access/place-response';

@Injectable({
    providedIn: 'root'
})
export class SharedPlaceService {
    private placeSubject = new BehaviorSubject<PlaceResponse | null>(null);
    place$ = this.placeSubject.asObservable();

    setPlace(place: PlaceResponse) {
        this.placeSubject.next(place);
    }

    clearPlace() {
        this.placeSubject.next(null);
    }
}
