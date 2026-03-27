import { Component, Input, ViewChild } from '@angular/core';
import { PhotoGalleryComponent } from '../../../shared/ui/photo-gallery/photo-gallery.component';

@Component({
  selector: 'app-profile-gallery-grid',
  imports: [PhotoGalleryComponent],
  templateUrl: './profile-gallery-grid.component.html',
  styleUrl: './profile-gallery-grid.component.css'
})
export class ProfileGalleryGridComponent {
  @Input() photos: string[] = [];
  @Input() alt: string = '';
  @ViewChild('viewer') viewer?: PhotoGalleryComponent;

  /** Max photos visible in the bento grid before "+N" overlay */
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
