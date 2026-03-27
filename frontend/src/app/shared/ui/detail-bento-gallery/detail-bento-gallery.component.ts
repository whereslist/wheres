import { Component, Input, ViewChild } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { PhotoGalleryComponent } from '../photo-gallery/photo-gallery.component';

@Component({
  selector: 'app-detail-bento-gallery',
  imports: [MatIconModule, TranslateModule, PhotoGalleryComponent],
  templateUrl: './detail-bento-gallery.component.html',
  styleUrl: './detail-bento-gallery.component.css'
})
export class DetailBentoGalleryComponent {
  @Input() photos: string[] = [];
  @Input() alt: string = '';
  @ViewChild('viewer') viewer?: PhotoGalleryComponent;

  readonly MAX_VISIBLE = 5;

  get visiblePhotos(): string[] {
    return this.photos.slice(0, this.MAX_VISIBLE);
  }

  get overflowCount(): number {
    return Math.max(0, this.photos.length - this.MAX_VISIBLE);
  }

  open(index: number): void {
    this.viewer?.openAt(index);
  }
}
