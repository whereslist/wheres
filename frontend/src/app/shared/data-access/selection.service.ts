import {Injectable} from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class SelectionService<T> {
  private selectedItem: T | null = null;

  setItem(item: T) {
    this.selectedItem = item;
  }

  getItem(): T | null {
    return this.selectedItem;
  }

  clear() {
    this.selectedItem = null;
  }
}
