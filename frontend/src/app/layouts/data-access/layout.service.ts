import {Injectable} from '@angular/core';
import {BehaviorSubject} from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class LayoutService {
  private _isSidebarCollapsed = new BehaviorSubject<boolean>(false);
  private _isMobile = new BehaviorSubject<boolean>(false);

  isSidebarCollapsed$ = this._isSidebarCollapsed.asObservable();
  isMobile$ = this._isMobile.asObservable();

  constructor() {
  }

  setIsMobile(isMobile: boolean): void {
    this._isMobile.next(isMobile);
  }

  setIsSidebarCollapsed(isCollapsed: boolean): void {
    this._isSidebarCollapsed.next(isCollapsed);
  }

  toggleSidebar(): void {
    this._isSidebarCollapsed.next(!this._isSidebarCollapsed.value);
  }
}
