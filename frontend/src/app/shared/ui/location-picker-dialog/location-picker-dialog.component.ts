import {
    AfterViewInit,
    Component,
    ElementRef,
    inject,
    NgZone,
    OnDestroy,
    signal,
    ViewChild
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSliderModule } from '@angular/material/slider';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatTooltipModule } from '@angular/material/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { Map, Marker, GeoJSONSource } from 'mapbox-gl';
import { Subject, debounceTime, distinctUntilChanged, switchMap, of, catchError } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { GeocodingService } from '../../../geocoding/data-access/geocoding.service';
import { GeocodingSuggestionDto } from '../../../geocoding/data-access/model/geocoding-suggestion.dto';
import { LocationService } from '../../../shared/data-access/location.service';

/** Generate a GeoJSON polygon circle (no turf dependency). */
function createGeoJsonCircle(lon: number, lat: number, radiusKm: number, steps = 64): GeoJSON.Feature<GeoJSON.Polygon> {
    const coords: [number, number][] = [];
    const distRad = radiusKm / 6371; // Earth radius in km
    const latRad = (lat * Math.PI) / 180;
    const lonRad = (lon * Math.PI) / 180;

    for (let i = 0; i <= steps; i++) {
        const bearing = (2 * Math.PI * i) / steps;
        const pLat = Math.asin(
            Math.sin(latRad) * Math.cos(distRad) +
            Math.cos(latRad) * Math.sin(distRad) * Math.cos(bearing)
        );
        const pLon = lonRad + Math.atan2(
            Math.sin(bearing) * Math.sin(distRad) * Math.cos(latRad),
            Math.cos(distRad) - Math.sin(latRad) * Math.sin(pLat)
        );
        coords.push([(pLon * 180) / Math.PI, (pLat * 180) / Math.PI]);
    }

    return {
        type: 'Feature',
        properties: {},
        geometry: { type: 'Polygon', coordinates: [coords] }
    };
}

const CIRCLE_SOURCE = 'radius-circle';
const CIRCLE_FILL = 'radius-circle-fill';
const CIRCLE_OUTLINE = 'radius-circle-outline';

@Component({
    selector: 'app-location-picker-dialog',
    imports: [
        CommonModule,
        FormsModule,
        TranslateModule,
        MatDialogModule,
        MatButtonModule,
        MatIconModule,
        MatSliderModule,
        MatInputModule,
        MatFormFieldModule,
        MatProgressSpinnerModule,
        MatAutocompleteModule,
        MatTooltipModule,
    ],
    templateUrl: './location-picker-dialog.component.html',
    styleUrl: './location-picker-dialog.component.css'
})
export class LocationPickerDialogComponent implements AfterViewInit, OnDestroy {

    @ViewChild('mapEl') mapContainer!: ElementRef;

    private readonly zone = inject(NgZone);
    private readonly geocodingService = inject(GeocodingService);
    private readonly locationService = inject(LocationService);
    private readonly dialogRef = inject(MatDialogRef<LocationPickerDialogComponent>);

    private map?: Map;
    private marker?: Marker;

    /* ── State ── */
    readonly lat = signal<number | null>(this.locationService.latitude());
    readonly lon = signal<number | null>(this.locationService.longitude());
    readonly radiusKm = signal(this.locationService.radiusKm());
    readonly cityName = signal<string | null>(this.locationService.cityName());
    readonly locating = signal(false);
    readonly searchQuery = signal('');
    readonly suggestions = signal<GeocodingSuggestionDto[]>([]);
    readonly searching = signal(false);

    /* ── Search typeahead ── */
    private readonly searchSubject = new Subject<string>();

    constructor() {
        this.searchSubject.pipe(
            debounceTime(350),
            distinctUntilChanged(),
            switchMap(q => {
                if (!q || q.length < 3) {
                    this.suggestions.set([]);
                    return of([]);
                }
                this.searching.set(true);
                return this.geocodingService.forwardGeocoding(q, undefined, undefined, 'place,locality,neighborhood').pipe(
                    catchError(() => of([]))
                );
            })
        ).subscribe(results => {
            this.suggestions.set(results);
            this.searching.set(false);
        });
    }

    /* ── Lifecycle ── */

    ngAfterViewInit(): void {
        const initLat = this.lat() ?? -15.7797;
        const initLon = this.lon() ?? -47.9297;
        const zoom = this.lat() ? 12 : 4;

        this.map = new Map({
            container: this.mapContainer.nativeElement,
            style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih',
            center: [initLon, initLat],
            zoom,
            accessToken: environment.MAPBOX_TOKEN,
            customAttribution: '© Wheres'
        });

        this.map.on('load', () => {
            this.addCircleLayer();
            if (this.lat() !== null && this.lon() !== null) {
                this.setMarker(this.lon()!, this.lat()!);
                this.updateCircle();
            }
        });

        this.map.on('click', (e) => {
            const { lng, lat } = e.lngLat;
            this.zone.run(() => {
                this.lat.set(lat);
                this.lon.set(lng);
                this.setMarker(lng, lat);
                this.updateCircle();
                this.reverseGeocodeCity(lng, lat);
            });
        });
    }

    ngOnDestroy(): void {
        this.map?.remove();
        this.searchSubject.complete();
    }

    /* ── Actions ── */

    onSearchInput(query: string): void {
        this.searchQuery.set(query);
        this.searchSubject.next(query);
    }

    selectSuggestion(suggestion: GeocodingSuggestionDto): void {
        this.lat.set(suggestion.latitude);
        this.lon.set(suggestion.longitude);
        this.cityName.set(suggestion.name);
        this.searchQuery.set(suggestion.name);
        this.suggestions.set([]);

        this.setMarker(suggestion.longitude, suggestion.latitude);
        this.updateCircle();
        this.map?.flyTo({ center: [suggestion.longitude, suggestion.latitude], zoom: 12 });
    }

    onRadiusChange(value: number): void {
        this.radiusKm.set(value);
        this.updateCircle();
    }

    async useMyLocation(): Promise<void> {
        if (!navigator.geolocation) return;

        this.locating.set(true);
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                this.zone.run(() => {
                    const lat = pos.coords.latitude;
                    const lon = pos.coords.longitude;
                    this.lat.set(lat);
                    this.lon.set(lon);
                    this.locating.set(false);

                    this.setMarker(lon, lat);
                    this.updateCircle();
                    this.map?.flyTo({ center: [lon, lat], zoom: 12 });
                    this.reverseGeocodeCity(lon, lat);
                });
            },
            () => {
                this.zone.run(() => this.locating.set(false));
            },
            { enableHighAccuracy: false, timeout: 10000 }
        );
    }

    save(): void {
        const lat = this.lat();
        const lon = this.lon();
        if (lat === null || lon === null) return;

        this.locationService.setLocation(lat, lon, this.cityName(), this.radiusKm());
        this.dialogRef.close(true);
    }

    cancel(): void {
        this.dialogRef.close(false);
    }

    /* ── Private helpers ── */

    private setMarker(lng: number, lat: number): void {
        if (this.marker) {
            this.marker.setLngLat([lng, lat]);
        } else {
            this.marker = new Marker({ color: '#1976d2' })
                .setLngLat([lng, lat])
                .addTo(this.map!);
        }
    }

    private addCircleLayer(): void {
        if (!this.map) return;

        this.map.addSource(CIRCLE_SOURCE, {
            type: 'geojson',
            data: { type: 'FeatureCollection', features: [] }
        });

        this.map.addLayer({
            id: CIRCLE_FILL,
            type: 'fill',
            source: CIRCLE_SOURCE,
            paint: {
                'fill-color': '#1976d2',
                'fill-opacity': 0.08
            }
        });

        this.map.addLayer({
            id: CIRCLE_OUTLINE,
            type: 'line',
            source: CIRCLE_SOURCE,
            paint: {
                'line-color': '#1976d2',
                'line-width': 1.5,
                'line-dasharray': [3, 2]
            }
        });
    }

    private updateCircle(): void {
        if (!this.map) return;
        const lat = this.lat();
        const lon = this.lon();
        if (lat === null || lon === null) return;

        const circle = createGeoJsonCircle(lon, lat, this.radiusKm());

        const source = this.map.getSource(CIRCLE_SOURCE) as GeoJSONSource;
        if (source) {
            source.setData(circle);
        }
    }

    private reverseGeocodeCity(lon: number, lat: number): void {
        this.geocodingService.reverseGeocoding(lon, lat, undefined, 'place')
            .subscribe({
                next: (suggestions) => {
                    if (suggestions.length > 0) {
                        this.cityName.set(suggestions[0].name);
                    } else {
                        this.cityName.set(null);
                    }
                },
                error: () => this.cityName.set(null)
            });
    }
}
