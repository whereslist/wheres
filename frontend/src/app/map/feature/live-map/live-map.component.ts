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
import { Router } from '@angular/router';
import { Map, GeoJSONSource } from 'mapbox-gl';
import { Subject, catchError, debounceTime, distinctUntilChanged, of, switchMap, takeUntil } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { LocationSearchService } from '../../../address/data-access/location-search.service';
import { GeocodingSuggestionDto } from '../../../geocoding/data-access/model/geocoding-suggestion.dto';
import { LocationService } from '../../../shared/data-access/location.service';
import { getCartoonMarkerColor, getCartoonMarkerDataUrl, loadCartoonMarkerImage } from '../../../shared/util/cartoon-marker.util';
import { MapService } from '../../data-access/map.service';
import { MapItemDto, MapItemType, MapTimeFilter } from '../../data-access/model/map-item.dto';
import { TranslateModule } from '@ngx-translate/core';

const TYPE_COLORS: Record<MapItemType, string> = {
  PLACE: getCartoonMarkerColor('PLACE'),
  EVENT: getCartoonMarkerColor('EVENT'),
  ACTIVITY: getCartoonMarkerColor('ACTIVITY'),
  ALERT: getCartoonMarkerColor('ALERT')
};

const TYPE_ICONS: Record<MapItemType, string> = {
  PLACE:    'storefront',
  EVENT:    'event',
  ACTIVITY: 'event_repeat',
  ALERT:    'warning'
};

const PREVIEW_MARKER_URLS: Record<MapItemType, string> = {
  PLACE: getCartoonMarkerDataUrl('PLACE', { size: 76 }),
  EVENT: getCartoonMarkerDataUrl('EVENT', { size: 76 }),
  ACTIVITY: getCartoonMarkerDataUrl('ACTIVITY', { size: 76 }),
  ALERT: getCartoonMarkerDataUrl('ALERT', { size: 76 })
};
const SEARCH_ADDRESS_MARKER_URL = getCartoonMarkerDataUrl('LOCATION', { size: 68 });

const SOURCE_ID = 'map-items';
const CLUSTER_RADIUS = 50;
const CLUSTER_MAX_ZOOM = 14;
const OVERLAP_GROUP_PRECISION = 6;
const OVERLAP_RING_CAPACITY = 6;

@Component({
  selector: 'app-live-map',
  standalone: true,
  imports: [TranslateModule],
  templateUrl: './live-map.component.html',
  styleUrl: './live-map.component.css'
})
export class LiveMapComponent implements AfterViewInit, OnDestroy {

  @ViewChild('mapContainer') mapContainer!: ElementRef;

  private readonly zone = inject(NgZone);
  private readonly router = inject(Router);
  private readonly locationSearchService = inject(LocationSearchService);
  private readonly locationService = inject(LocationService);
  private readonly mapService = inject(MapService);

  private map?: Map;
  private items: MapItemDto[] = [];
  private readonly moveEnd$ = new Subject<void>();
  private readonly searchQuery$ = new Subject<string>();
  private readonly destroy$ = new Subject<void>();
  private layersReady = false;

  selectedItem = signal<MapItemDto | null>(null);
  loading = signal(false);
  activeFilter = signal<MapTimeFilter>('NOW');
  searchQuery = signal('');
  searchDropdownOpen = signal(false);
  searchingAddresses = signal(false);
  localSearchResults = signal<MapItemDto[]>([]);
  addressSearchResults = signal<GeocodingSuggestionDto[]>([]);

  readonly filters: { value: MapTimeFilter; labelKey: string }[] = [
    { value: 'NOW', labelKey: 'map.filter.now' },
    { value: 'TODAY', labelKey: 'map.filter.today' },
    { value: 'THIS_WEEK', labelKey: 'map.filter.this_week' }
  ];

  setFilter(filter: MapTimeFilter): void {
    this.activeFilter.set(filter);
    this.loadItems();
  }

  ngAfterViewInit(): void {
    this.setupSearch();
    this.initMap();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    this.searchQuery$.complete();
    this.map?.remove();
  }

  goBack(): void {
    this.router.navigate(['/feed']);
  }

  recenter(): void {
    const lat = this.locationService.latitude();
    const lon = this.locationService.longitude();
    if (lat && lon && this.map) {
      this.map.flyTo({ center: [lon, lat], zoom: 14 });
    }
  }

  closePreview(): void {
    this.selectedItem.set(null);
  }

  onSearchInput(rawValue: string): void {
    const query = rawValue.replace(/^\s+/, '');
    const trimmedQuery = query.trim();

    this.searchQuery.set(query);
    this.searchDropdownOpen.set(true);
    this.localSearchResults.set(this.filterMapItems(trimmedQuery));
    this.searchingAddresses.set(trimmedQuery.length >= 3);
    this.searchQuery$.next(trimmedQuery);
  }

  onSearchFocusIn(): void {
    this.searchDropdownOpen.set(true);
  }

  onSearchFocusOut(event: FocusEvent): void {
    const current = event.currentTarget as HTMLElement | null;
    const related = event.relatedTarget as Node | null;

    if (current && related && current.contains(related)) {
      return;
    }

    this.searchDropdownOpen.set(false);
  }

  onSearchSubmit(): void {
    const localResult = this.localSearchResults()[0];
    if (localResult) {
      this.selectMapItemResult(localResult);
      return;
    }

    const addressResult = this.addressSearchResults()[0];
    if (addressResult) {
      this.selectAddressResult(addressResult);
    }
  }

  clearSearch(): void {
    this.searchQuery.set('');
    this.searchingAddresses.set(false);
    this.localSearchResults.set([]);
    this.addressSearchResults.set([]);
    this.searchQuery$.next('');
  }

  shouldShowSearchDropdown(): boolean {
    return this.searchDropdownOpen() && (
      this.searchingAddresses()
      || this.localSearchResults().length > 0
      || this.addressSearchResults().length > 0
      || this.searchQuery().trim().length >= 2
    );
  }

  selectMapItemResult(item: MapItemDto): void {
    this.selectedItem.set(item);
    this.searchQuery.set(item.title);
    this.searchDropdownOpen.set(false);
    this.localSearchResults.set([]);
    this.addressSearchResults.set([]);
    this.searchingAddresses.set(false);
    this.searchQuery$.next('');

    if (this.map) {
      this.map.flyTo({
        center: [item.longitude, item.latitude],
        zoom: Math.max(this.map.getZoom(), 15)
      });
    }
  }

  selectAddressResult(result: GeocodingSuggestionDto): void {
    this.selectedItem.set(null);
    this.searchQuery.set(result.fullAddress);
    this.searchDropdownOpen.set(false);
    this.localSearchResults.set([]);
    this.addressSearchResults.set([]);
    this.searchingAddresses.set(false);
    this.searchQuery$.next('');

    if (this.map) {
      this.map.flyTo({
        center: [result.longitude, result.latitude],
        zoom: Math.max(this.map.getZoom(), 15.5)
      });
    }
  }

  navigateToDetail(): void {
    const item = this.selectedItem();
    if (!item) return;

    switch (item.type) {
      case 'PLACE':
      case 'EVENT':
        this.router.navigate(['/', item.slug]);
        break;
      case 'ACTIVITY':
        this.router.navigate(['/act', item.slug]);
        break;
      case 'ALERT':
        this.router.navigate(['/alert', item.slug]);
        break;
    }
  }

  getTypeColor(type: MapItemType): string {
    return TYPE_COLORS[type] ?? '#666';
  }

  getTypeIcon(type: MapItemType): string {
    return TYPE_ICONS[type] ?? 'place';
  }

  getFeedTypeKey(type: MapItemType): string {
    return type === 'ALERT' ? 'NEIGHBORHOOD_ALERT' : type;
  }

  getTypeSoftColor(type: MapItemType, alpha: number = 0.16): string {
    return this.hexToRgba(this.getTypeColor(type), alpha);
  }

  getTypeMarkerPreviewUrl(type: MapItemType): string {
    return PREVIEW_MARKER_URLS[type] ?? PREVIEW_MARKER_URLS.PLACE;
  }

  getAddressMarkerPreviewUrl(): string {
    return SEARCH_ADDRESS_MARKER_URL;
  }

  getMapSearchSubtitle(item: MapItemDto): string {
    return item.subtitle || item.evidenceDetail || '';
  }

  private initMap(): void {
    if (!environment.MAPBOX_TOKEN) return;

    const lat = this.locationService.latitude() ?? -23.55;
    const lon = this.locationService.longitude() ?? -46.63;
    const radiusKm = this.locationService.radiusKm();
    const zoom = this.radiusToZoom(radiusKm);

    this.zone.runOutsideAngular(() => {
      this.map = new Map({
        container: this.mapContainer.nativeElement,
        style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih',
        center: [lon, lat],
        zoom,
        accessToken: environment.MAPBOX_TOKEN,
        customAttribution: '© Wheres'
      });

      this.map.on('load', () => {
        void this.initializeLayers();
      });

      this.map.on('moveend', () => {
        this.moveEnd$.next();
      });

      // Click on cluster → zoom in
      this.map.on('click', 'clusters', (e) => {
        const features = this.map!.queryRenderedFeatures(e.point, { layers: ['clusters'] });
        if (!features.length) return;
        const clusterId = features[0].properties!['cluster_id'];
        (this.map!.getSource(SOURCE_ID) as GeoJSONSource).getClusterExpansionZoom(clusterId, (err, zoom) => {
          if (err || zoom == null) return;
          this.map!.easeTo({
            center: (features[0].geometry as any).coordinates,
            zoom
          });
        });
      });

      // Click on unclustered point → show preview
      this.map.on('click', 'unclustered-points', (e) => {
        const features = this.map!.queryRenderedFeatures(e.point, { layers: ['unclustered-points'] });
        if (!features.length) return;
        const props = features[0].properties!;
        const item = this.items.find(i => i.slug === props['slug']);
        if (item) {
          this.zone.run(() => this.selectedItem.set(item));
        }
      });

      // Click on empty area → close preview
      this.map.on('click', (e) => {
        const features = this.map!.queryRenderedFeatures(e.point, {
          layers: ['clusters', 'unclustered-points']
        });
        if (features.length === 0) {
          this.zone.run(() => this.selectedItem.set(null));
        }
      });

      // Cursor style
      this.map.on('mouseenter', 'clusters', () => {
        this.map!.getCanvas().style.cursor = 'pointer';
      });
      this.map.on('mouseleave', 'clusters', () => {
        this.map!.getCanvas().style.cursor = '';
      });
      this.map.on('mouseenter', 'unclustered-points', () => {
        this.map!.getCanvas().style.cursor = 'pointer';
      });
      this.map.on('mouseleave', 'unclustered-points', () => {
        this.map!.getCanvas().style.cursor = '';
      });
    });

    this.moveEnd$.pipe(
      debounceTime(500),
      takeUntil(this.destroy$)
    ).subscribe(() => this.loadItems());
  }

  private setupSearch(): void {
    this.searchQuery$.pipe(
      debounceTime(240),
      distinctUntilChanged(),
      switchMap((query) => {
        if (query.length < 3) {
          return of([] as GeocodingSuggestionDto[]);
        }

        return this.locationSearchService.searchGeocodingOnly(query).pipe(
          catchError(() => of([] as GeocodingSuggestionDto[]))
        );
      }),
      takeUntil(this.destroy$)
    ).subscribe((results) => {
      const activeQuery = this.searchQuery().trim();

      if (activeQuery.length < 3) {
        this.addressSearchResults.set([]);
        this.searchingAddresses.set(false);
        return;
      }

      this.addressSearchResults.set(results.slice(0, 5));
      this.searchingAddresses.set(false);
    });
  }

  private async initializeLayers(): Promise<void> {
    await this.setupSourceAndLayers();
    this.loadItems();
  }

  private async setupSourceAndLayers(): Promise<void> {
    if (!this.map || this.layersReady) return;

    // Register marker icons for each type
    await this.registerMarkerImages();

    // GeoJSON source with clustering
    this.map.addSource(SOURCE_ID, {
      type: 'geojson',
      data: { type: 'FeatureCollection', features: [] },
      cluster: true,
      clusterRadius: CLUSTER_RADIUS,
      clusterMaxZoom: CLUSTER_MAX_ZOOM
    });

    // Cluster circles
    this.map.addLayer({
      id: 'clusters',
      type: 'circle',
      source: SOURCE_ID,
      filter: ['has', 'point_count'],
      paint: {
        'circle-color': '#1a1a1a',
        'circle-radius': [
          'step', ['get', 'point_count'],
          16,
          10, 20,
          30, 26
        ],
        'circle-stroke-width': 2,
        'circle-stroke-color': '#fff'
      }
    });

    // Cluster count text
    this.map.addLayer({
      id: 'cluster-count',
      type: 'symbol',
      source: SOURCE_ID,
      filter: ['has', 'point_count'],
      layout: {
        'text-field': '{point_count_abbreviated}',
        'text-size': 12,
        'text-allow-overlap': true
      },
      paint: {
        'text-color': '#ffffff'
      }
    });

    // Unclustered points — the custom cartoon marker itself
    this.map.addLayer({
      id: 'unclustered-points',
      type: 'symbol',
      source: SOURCE_ID,
      filter: ['!', ['has', 'point_count']],
      minzoom: 12,
      layout: {
        'icon-image': [
          'concat',
          'marker-',
          ['get', 'type'],
          ['case', ['boolean', ['get', 'isLive'], false], '-live', '']
        ],
        'icon-size': [
          'interpolate', ['linear'], ['zoom'],
          12, 0.5,
          14, 0.62,
          16, 0.74
        ],
        'icon-anchor': 'bottom',
        'icon-allow-overlap': true,
        'icon-ignore-placement': true
      }
    });

    // Labels — only at zoom >= 14
    this.map.addLayer({
      id: 'point-labels',
      type: 'symbol',
      source: SOURCE_ID,
      filter: ['!', ['has', 'point_count']],
      minzoom: 14,
      layout: {
        'text-field': ['get', 'title'],
        'text-size': 11,
        'text-offset': [0, -3.25],
        'text-anchor': 'bottom',
        'text-max-width': 10,
        'text-allow-overlap': false
      },
      paint: {
        'text-color': '#1a1a1a',
        'text-halo-color': '#ffffff',
        'text-halo-width': 1.5
      }
    });

    this.layersReady = true;
  }

  /**
   * Creates SVG-based marker images for each entity type
   * and registers them in the Mapbox style so symbol layers can reference them.
   */
  private async registerMarkerImages(): Promise<void> {
    if (!this.map) return;

    const registrations: Promise<{ id: string; image: HTMLImageElement }>[] = [];

    for (const type of Object.keys(TYPE_COLORS) as MapItemType[]) {
      for (const live of [false, true] as const) {
        const id = `marker-${type}${live ? '-live' : ''}`;
        if (this.map.hasImage(id)) continue;

        registrations.push(
          loadCartoonMarkerImage(type, { live, size: 96 }).then((image) => ({ id, image }))
        );
      }
    }

    const images = await Promise.all(registrations);

    for (const { id, image } of images) {
      if (this.map && !this.map.hasImage(id)) {
        this.map.addImage(id, image, { pixelRatio: 2 });
      }
    }
  }

  private static readonly MIN_ZOOM_TO_FETCH = 12;

  private loadItems(): void {
    if (!this.map) return;

    // Don't fetch when zoomed out too far — viewport too large
    if (this.map.getZoom() < LiveMapComponent.MIN_ZOOM_TO_FETCH) {
      this.items = [];
      this.updateSource([]);
      return;
    }

    const bounds = this.map.getBounds();
    if (!bounds) return;
    const sw = bounds.getSouthWest();
    const ne = bounds.getNorthEast();

    this.zone.run(() => this.loading.set(true));

    this.mapService.getLiveItems(sw.lat, sw.lng, ne.lat, ne.lng, this.activeFilter())
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (items) => {
          this.items = items;
          this.updateSource(items);
          if (this.searchQuery().trim().length > 0) {
            this.localSearchResults.set(this.filterMapItems(this.searchQuery().trim()));
          }
          this.zone.run(() => this.loading.set(false));
        },
        error: () => {
          this.zone.run(() => this.loading.set(false));
        }
      });
  }

  private updateSource(items: MapItemDto[]): void {
    if (!this.map || !this.layersReady) return;

    const source = this.map.getSource(SOURCE_ID) as GeoJSONSource;
    if (!source) return;

    const positionedItems = this.positionCoincidentItems(items);

    const features: GeoJSON.Feature[] = positionedItems.map(({ item, latitude, longitude }) => ({
      type: 'Feature' as const,
      geometry: {
        type: 'Point' as const,
        coordinates: [longitude, latitude]
      },
      properties: {
        slug: item.slug,
        type: item.type,
        title: item.title,
        color: TYPE_COLORS[item.type] ?? '#666',
        isLive: item.evidenceTag === 'open_now' || item.evidenceTag === 'happening_now'
      }
    }));

    source.setData({ type: 'FeatureCollection', features });
  }

  private positionCoincidentItems(items: MapItemDto[]): Array<{ item: MapItemDto; latitude: number; longitude: number }> {
    const validItems = items.filter((item) => Number.isFinite(item.latitude) && Number.isFinite(item.longitude));
    const groups = new globalThis.Map<string, MapItemDto[]>();

    for (const item of validItems) {
      const key = `${item.latitude.toFixed(OVERLAP_GROUP_PRECISION)}:${item.longitude.toFixed(OVERLAP_GROUP_PRECISION)}`;
      const group = groups.get(key);

      if (group) {
        group.push(item);
      } else {
        groups.set(key, [item]);
      }
    }

    return Array.from(groups.values()).flatMap((group) => this.positionCoincidentGroup(group));
  }

  private positionCoincidentGroup(group: MapItemDto[]): Array<{ item: MapItemDto; latitude: number; longitude: number }> {
    if (group.length <= 1) {
      return group.map((item) => ({
        item,
        latitude: item.latitude,
        longitude: item.longitude
      }));
    }

    const ordered = [...group].sort((left, right) => {
      const priority = this.getMapRenderPriority(left.type) - this.getMapRenderPriority(right.type);
      if (priority !== 0) return priority;
      return left.title.localeCompare(right.title);
    });

    const anchorIndex = ordered.findIndex((item) => item.type === 'PLACE');
    const anchor = anchorIndex >= 0 ? ordered[anchorIndex] : ordered[0];
    const orbitingItems = ordered.filter((item) => item.slug !== anchor.slug);
    const positioned: Array<{ item: MapItemDto; latitude: number; longitude: number }> = [
      {
        item: anchor,
        latitude: anchor.latitude,
        longitude: anchor.longitude
      }
    ];

    let consumed = 0;
    let ring = 0;

    while (consumed < orbitingItems.length) {
      const ringSize = Math.min(OVERLAP_RING_CAPACITY + (ring * 2), orbitingItems.length - consumed);
      const pixelRadius = 22 + (ring * 14);
      const radiusMeters = this.pixelsToMeters(pixelRadius, anchor.latitude);
      const startAngle = (-Math.PI / 2) + (ring % 2 === 0 ? 0 : Math.PI / ringSize);

      for (let index = 0; index < ringSize; index++) {
        const item = orbitingItems[consumed + index];
        const angle = startAngle + ((Math.PI * 2 * index) / ringSize);
        const offset = this.offsetCoordinate(anchor.latitude, anchor.longitude, radiusMeters, angle);

        positioned.push({
          item,
          latitude: offset.latitude,
          longitude: offset.longitude
        });
      }

      consumed += ringSize;
      ring += 1;
    }

    return positioned;
  }

  private filterMapItems(query: string): MapItemDto[] {
    if (query.length < 1) {
      return [];
    }

    const normalizedQuery = this.normalizeSearchText(query);
    if (!normalizedQuery) {
      return [];
    }

    return [...this.items]
      .filter((item) => this.getSearchableMapText(item).includes(normalizedQuery))
      .sort((left, right) => this.getMapSearchScore(left, normalizedQuery) - this.getMapSearchScore(right, normalizedQuery))
      .slice(0, 5);
  }

  private radiusToZoom(radiusKm: number): number {
    if (radiusKm <= 1) return 16;
    if (radiusKm <= 2) return 15;
    if (radiusKm <= 5) return 14;
    if (radiusKm <= 10) return 13;
    if (radiusKm <= 25) return 12;
    if (radiusKm <= 50) return 11;
    return 10;
  }

  private hexToRgba(hex: string, alpha: number): string {
    const normalized = hex.replace('#', '');
    const red = Number.parseInt(normalized.slice(0, 2), 16);
    const green = Number.parseInt(normalized.slice(2, 4), 16);
    const blue = Number.parseInt(normalized.slice(4, 6), 16);

    return `rgba(${red}, ${green}, ${blue}, ${alpha})`;
  }

  private getMapRenderPriority(type: MapItemType): number {
    switch (type) {
      case 'PLACE':
        return 0;
      case 'EVENT':
        return 1;
      case 'ACTIVITY':
        return 2;
      case 'ALERT':
        return 3;
      default:
        return 99;
    }
  }

  private getMapSearchScore(item: MapItemDto, query: string): number {
    const normalizedTitle = this.normalizeSearchText(item.title);
    const normalizedSubtitle = this.normalizeSearchText(item.subtitle || item.evidenceDetail || '');

    if (normalizedTitle === query) return 0;
    if (normalizedTitle.startsWith(query)) return 1;
    if (normalizedSubtitle.startsWith(query)) return 2;
    if (normalizedTitle.includes(query)) return 3;
    return 4;
  }

  private getSearchableMapText(item: MapItemDto): string {
    return this.normalizeSearchText([
      item.title,
      item.subtitle,
      item.evidenceDetail
    ].filter(Boolean).join(' '));
  }

  private normalizeSearchText(value: string): string {
    return value
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }

  private pixelsToMeters(pixels: number, latitude: number): number {
    const zoom = this.map?.getZoom() ?? 14;
    const metersPerPixel = (156543.03392 * Math.cos((latitude * Math.PI) / 180)) / Math.pow(2, zoom);
    return Math.min(140, Math.max(28, pixels * metersPerPixel));
  }

  private offsetCoordinate(
    latitude: number,
    longitude: number,
    radiusMeters: number,
    angle: number
  ): { latitude: number; longitude: number } {
    const dx = Math.cos(angle) * radiusMeters;
    const dy = Math.sin(angle) * radiusMeters;
    const latitudeOffset = dy / 111320;
    const longitudeOffset = dx / (111320 * Math.max(Math.cos((latitude * Math.PI) / 180), 0.2));

    return {
      latitude: latitude + latitudeOffset,
      longitude: longitude + longitudeOffset
    };
  }
}
