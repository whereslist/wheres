import { Injectable } from '@angular/core';
import {SelectionService} from "../../shared/data-access/selection.service";

@Injectable({
    providedIn: 'root'
})
export class SelectionPlaceService extends SelectionService<any> {
}
