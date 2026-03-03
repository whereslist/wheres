import { Injectable, signal, computed } from '@angular/core';
import { GeocodingService } from '../../geocoding/data-access/geocoding.service';

export interface LocationState {
    latitude: number;
    longitude: number;
    cityName: string | null;
    radiusKm: number;
    source: 'browser' | 'manual';
}

const STORAGE_KEY = 'ws_location';

interface StoredLocation {
    lat: number;
    lon: number;
    city: string | null;
    radius: number;
}

@Injectable({ providedIn: 'root' })
export class LocationService {

    private readonly _latitude = signal<number | null>(null);
    private readonly _longitude = signal<number | null>(null);
    private readonly _cityName = signal<string | null>(null);
    private readonly _radiusKm = signal(25);
    private readonly _loading = signal(false);
    private readonly _error = signal<string | null>(null);
    private readonly _source = signal<'browser' | 'manual' | null>(null);

    /* ── Public readonly signals ── */
    readonly latitude = this._latitude.asReadonly();
    readonly longitude = this._longitude.asReadonly();
    readonly cityName = this._cityName.asReadonly();
    readonly radiusKm = this._radiusKm.asReadonly();
    readonly loading = this._loading.asReadonly();
    readonly error = this._error.asReadonly();
    readonly source = this._source.asReadonly();

    readonly hasLocation = computed(() => this._latitude() !== null && this._longitude() !== null);

    readonly summary = computed(() => {
        const city = this._cityName();
        const radius = this._radiusKm();
        if (!city) return `${radius} km`;
        return `${city} · ${radius} km`;
    });

    constructor(private readonly geocodingService: GeocodingService) {
        this.restoreFromStorage();
    }

    /** Set location manually (from the dialog map or search). */
    setLocation(lat: number, lon: number, cityName: string | null, radiusKm?: number): void {
        this._latitude.set(lat);
        this._longitude.set(lon);
        this._cityName.set(cityName);
        if (radiusKm !== undefined) this._radiusKm.set(radiusKm);
        this._source.set('manual');
        this._error.set(null);
        this.persistToStorage();
    }

    /** Update only the radius. */
    setRadius(km: number): void {
        this._radiusKm.set(km);
        this.persistToStorage();
    }

    /** Request browser geolocation + reverse-geocode for city name. */
    requestBrowserLocation(): Promise<void> {
        return new Promise((resolve) => {
            if (!navigator.geolocation) {
                this._error.set('location.noGeolocation');
                resolve();
                return;
            }

            this._loading.set(true);
            this._error.set(null);

            navigator.geolocation.getCurrentPosition(
                (position) => {
                    const lat = position.coords.latitude;
                    const lon = position.coords.longitude;
                    this._latitude.set(lat);
                    this._longitude.set(lon);
                    this._source.set('browser');
                    this._loading.set(false);

                    // Reverse-geocode to get city name
                    this.geocodingService.reverseGeocoding(lon, lat, undefined, 'place')
                        .subscribe({
                            next: (suggestions) => {
                                if (suggestions.length > 0) {
                                    this._cityName.set(suggestions[0].name);
                                }
                                this.persistToStorage();
                            },
                            error: () => {
                                this.persistToStorage();
                            }
                        });

                    resolve();
                },
                () => {
                    this._error.set('location.denied');
                    this._loading.set(false);
                    resolve();
                },
                { enableHighAccuracy: false, timeout: 10000, maximumAge: 300000 }
            );
        });
    }

    /** Try to auto-detect on first visit: restore from storage, or request browser geolocation. */
    autoInit(): void {
        if (this.hasLocation()) return;
        this.requestBrowserLocation();
    }

    /* ── Private ── */

    private persistToStorage(): void {
        const lat = this._latitude();
        const lon = this._longitude();
        if (lat === null || lon === null) return;

        const data: StoredLocation = {
            lat, lon,
            city: this._cityName(),
            radius: this._radiusKm()
        };
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
        } catch { /* quota exceeded, ignore */ }
    }

    private restoreFromStorage(): void {
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            if (!raw) return;
            const data: StoredLocation = JSON.parse(raw);
            if (typeof data.lat === 'number' && typeof data.lon === 'number') {
                this._latitude.set(data.lat);
                this._longitude.set(data.lon);
                this._cityName.set(data.city ?? null);
                this._radiusKm.set(data.radius ?? 25);
                this._source.set('manual');
            }
        } catch { /* corrupt data, ignore */ }
    }
}
