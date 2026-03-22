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
import { Subject, debounceTime, takeUntil } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { LocationService } from '../../../shared/data-access/location.service';
import { MapService } from '../../data-access/map.service';
import { MapItemDto, MapItemType, MapTimeFilter } from '../../data-access/model/map-item.dto';
import { TranslateModule } from '@ngx-translate/core';

const TYPE_COLORS: Record<MapItemType, string> = {
  PLACE:    '#2e7d32',
  EVENT:    '#7b1fa2',
  ACTIVITY: '#00897b',
  ALERT:    '#E53935'
};

const TYPE_ICONS: Record<MapItemType, string> = {
  PLACE:    'storefront',
  EVENT:    'event',
  ACTIVITY: 'event_repeat',
  ALERT:    'warning'
};

const SOURCE_ID = 'map-items';
const CLUSTER_RADIUS = 50;
const CLUSTER_MAX_ZOOM = 14;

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
  private readonly locationService = inject(LocationService);
  private readonly mapService = inject(MapService);

  private map?: Map;
  private items: MapItemDto[] = [];
  private readonly moveEnd$ = new Subject<void>();
  private readonly destroy$ = new Subject<void>();
  private layersReady = false;

  selectedItem = signal<MapItemDto | null>(null);
  loading = signal(false);
  activeFilter = signal<MapTimeFilter>('NOW');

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
    this.initMap();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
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
        this.setupSourceAndLayers();
        this.loadItems();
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

  private setupSourceAndLayers(): void {
    if (!this.map || this.layersReady) return;

    // Register marker icons for each type
    this.registerMarkerImages();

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

    // Live glow ring (behind the point, only for live items)
    this.map.addLayer({
      id: 'live-glow',
      type: 'circle',
      source: SOURCE_ID,
      filter: ['all',
        ['!', ['has', 'point_count']],
        ['==', ['get', 'isLive'], true]
      ],
      paint: {
        'circle-color': ['get', 'color'],
        'circle-radius': [
          'interpolate', ['linear'], ['zoom'],
          12, 10,
          15, 18
        ],
        'circle-opacity': 0.25,
        'circle-blur': 0.6
      }
    });

    // Unclustered points — colored circle background
    this.map.addLayer({
      id: 'unclustered-points',
      type: 'circle',
      source: SOURCE_ID,
      filter: ['!', ['has', 'point_count']],
      paint: {
        'circle-color': ['get', 'color'],
        'circle-radius': [
          'interpolate', ['linear'], ['zoom'],
          12, 6,
          14, 12,
          16, 14
        ],
        'circle-stroke-width': 2,
        'circle-stroke-color': '#ffffff'
      }
    });

    // Unclustered points — icon on top of circle (visible at zoom >= 13)
    this.map.addLayer({
      id: 'unclustered-icons',
      type: 'symbol',
      source: SOURCE_ID,
      filter: ['!', ['has', 'point_count']],
      minzoom: 13,
      layout: {
        'icon-image': ['concat', 'marker-', ['get', 'type']],
        'icon-size': [
          'interpolate', ['linear'], ['zoom'],
          13, 0.45,
          16, 0.65
        ],
        'icon-allow-overlap': true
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
        'text-offset': [0, 1.8],
        'text-anchor': 'top',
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
   * Creates canvas-rendered marker images for each entity type
   * and registers them in the Mapbox style so symbol layers can reference them.
   */
  private registerMarkerImages(): void {
    if (!this.map) return;

    const icons: Record<MapItemType, string> = {
      PLACE:    '\uEA12', // storefront (Material Symbols codepoint)
      EVENT:    '\uE878', // event
      ACTIVITY: '\uE8DF', // event_repeat / update
      ALERT:    '\uE002'  // warning
    };

    for (const type of Object.keys(TYPE_COLORS) as MapItemType[]) {
      const id = `marker-${type}`;
      if (this.map.hasImage(id)) continue;

      const size = 48;
      const canvas = document.createElement('canvas');
      canvas.width = size;
      canvas.height = size;
      const ctx = canvas.getContext('2d')!;

      // White icon
      ctx.font = `${size * 0.5}px "Material Icons Outlined"`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = '#ffffff';
      ctx.fillText(icons[type], size / 2, size / 2);

      const imageData = ctx.getImageData(0, 0, size, size);
      this.map.addImage(id, imageData, { pixelRatio: 2 });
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

    const features: GeoJSON.Feature[] = items.map(item => ({
      type: 'Feature' as const,
      geometry: {
        type: 'Point' as const,
        coordinates: [item.longitude, item.latitude]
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

  private radiusToZoom(radiusKm: number): number {
    if (radiusKm <= 1) return 16;
    if (radiusKm <= 2) return 15;
    if (radiusKm <= 5) return 14;
    if (radiusKm <= 10) return 13;
    if (radiusKm <= 25) return 12;
    if (radiusKm <= 50) return 11;
    return 10;
  }
}
