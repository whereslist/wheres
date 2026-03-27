import {
  Component,
  ElementRef,
  Input,
  NgZone,
  OnDestroy,
  ViewChild,
  inject,
  signal
} from '@angular/core';
import { Map, Marker } from 'mapbox-gl';
import { environment } from '../../../../environments/environment';
import { createCartoonMarkerElement } from '../../../shared/util/cartoon-marker.util';

@Component({
  selector: 'app-profile-mini-map',
  imports: [],
  templateUrl: './profile-mini-map.component.html',
  styleUrl: './profile-mini-map.component.css'
})
export class ProfileMiniMapComponent implements OnDestroy {

  @Input({ required: true }) latitude!: number;
  @Input({ required: true }) longitude!: number;
  @Input() label?: string;

  @ViewChild('miniMap') mapContainer!: ElementRef;

  private zone = inject(NgZone);
  private map?: Map;
  private marker?: Marker;
  private initialized = false;

  public expanded = signal(false);

  toggle(): void {
    const willExpand = !this.expanded();
    this.expanded.set(willExpand);

    if (willExpand && !this.initialized) {
      setTimeout(() => this.initMap(), 320);
    }
  }

  private initMap(): void {
    if (this.initialized || !this.mapContainer?.nativeElement) return;
    if (!environment.MAPBOX_TOKEN) return;

    this.zone.runOutsideAngular(() => {
      this.map = new Map({
        container: this.mapContainer.nativeElement,
        style: 'mapbox://styles/alefmemtav/cmgwspx9f000p01s380pt4sih',
        center: [this.longitude, this.latitude],
        zoom: 14,
        accessToken: environment.MAPBOX_TOKEN,
        customAttribution: '© Wheres',
        interactive: false
      });

      this.marker = new Marker({
        element: createCartoonMarkerElement('PERSON', {
          size: 52,
          title: this.label ?? 'Profile location'
        }),
        anchor: 'bottom'
      })
        .setLngLat([this.longitude, this.latitude])
        .addTo(this.map);
    });

    this.initialized = true;
  }

  ngOnDestroy(): void {
    this.marker?.remove();
    this.map?.remove();
  }
}
