import { Injectable, signal } from '@angular/core';

export interface GeoCoords {
  lat: number;
  lon: number;
}

const STORAGE_KEY = 'wheres_last_coords';

/**
 * Provides the user's geolocation.
 * - Requests browser permission once and caches the result as a signal.
 * - Falls back to localStorage so the app isn't geo-blind on subsequent page loads.
 */
@Injectable({ providedIn: 'root' })
export class GeoLocationService {

  readonly coords = signal<GeoCoords | null>(this.loadFromStorage());

  constructor() {
    this.requestPosition();
  }

  private requestPosition(): void {
    if (!navigator.geolocation) return;
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        const c: GeoCoords = { lat: pos.coords.latitude, lon: pos.coords.longitude };
        this.coords.set(c);
        this.saveToStorage(c);
      },
      () => { /* permission denied or unavailable — keep cached value */ }
    );
  }

  private loadFromStorage(): GeoCoords | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  private saveToStorage(c: GeoCoords): void {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(c));
    } catch { /* ignore */ }
  }
}
