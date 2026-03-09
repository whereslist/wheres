import {
    Component,
    HostBinding,
    Input,
    Output,
    EventEmitter,
    signal,
    ElementRef,
    ViewChild,
    HostListener,
    OnChanges,
    SimpleChanges
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';

@Component({
    selector: 'app-photo-gallery',
    standalone: true,
    imports: [CommonModule, MatIconModule],
    templateUrl: './photo-gallery.component.html',
    styleUrl: './photo-gallery.component.css'
})
export class PhotoGalleryComponent implements OnChanges {
    @Input() photos: string[] = [];
    @Input() alt = '';
    @Input() startIndex = 0;
    @Input() showThumbnails = true;
    @Input() showCounter = true;
    @Input() showDots = false;
    @Input() rounded = true;
    @Input() viewerOnly = false;

    @HostBinding('class.viewer-only') get isViewerOnly() { return this.viewerOnly; }

    @Output() indexChange = new EventEmitter<number>();

    @ViewChild('track') trackEl!: ElementRef<HTMLDivElement>;

    activeIndex = signal(0);

    // ── Swipe state ──
    private touchStartX = 0;
    private touchStartY = 0;
    private isSwiping = false;
    private readonly SWIPE_THRESHOLD = 40;

    // ── Zoom state ──
    zoomOpen = signal(false);
    zoomScale = signal(1);
    zoomTranslateX = signal(0);
    zoomTranslateY = signal(0);
    private isPanning = false;
    private panStartX = 0;
    private panStartY = 0;
    private panBaseX = 0;
    private panBaseY = 0;
    private lastTapTime = 0;

    ngOnChanges(changes: SimpleChanges): void {
        if (changes['startIndex']) {
            this.activeIndex.set(this.startIndex);
        }
    }

    // ── Navigation ──

    goTo(index: number): void {
        if (index < 0 || index >= this.photos.length) return;
        this.activeIndex.set(index);
        this.indexChange.emit(index);
    }

    prev(): void {
        this.goTo(this.activeIndex() - 1);
    }

    next(): void {
        this.goTo(this.activeIndex() + 1);
    }

    get translateX(): string {
        return `translateX(-${this.activeIndex() * 100}%)`;
    }

    // ── Touch / swipe on carousel ──

    onTouchStart(e: TouchEvent): void {
        if (this.photos.length <= 1) return;
        this.touchStartX = e.touches[0].clientX;
        this.touchStartY = e.touches[0].clientY;
        this.isSwiping = false;
    }

    onTouchMove(e: TouchEvent): void {
        if (this.photos.length <= 1) return;
        const dx = e.touches[0].clientX - this.touchStartX;
        const dy = e.touches[0].clientY - this.touchStartY;
        if (Math.abs(dx) > Math.abs(dy) && Math.abs(dx) > 10) {
            this.isSwiping = true;
            e.preventDefault();
        }
    }

    onTouchEnd(e: TouchEvent): void {
        if (!this.isSwiping) return;
        const dx = e.changedTouches[0].clientX - this.touchStartX;
        if (dx < -this.SWIPE_THRESHOLD) this.next();
        else if (dx > this.SWIPE_THRESHOLD) this.prev();
        this.isSwiping = false;
    }

    // ── Zoom overlay ──

    openAt(index: number): void {
        this.goTo(index);
        this.openZoom();
    }

    openZoom(): void {
        this.zoomScale.set(1);
        this.zoomTranslateX.set(0);
        this.zoomTranslateY.set(0);
        this.zoomOpen.set(true);
    }

    closeZoom(): void {
        this.zoomOpen.set(false);
    }

    onZoomImageClick(e: MouseEvent): void {
        e.stopPropagation();
        const now = Date.now();
        if (now - this.lastTapTime < 300) {
            // double-click toggles zoom
            if (this.zoomScale() > 1) {
                this.zoomScale.set(1);
                this.zoomTranslateX.set(0);
                this.zoomTranslateY.set(0);
            } else {
                this.zoomScale.set(2.5);
            }
        }
        this.lastTapTime = now;
    }

    onZoomWheel(e: WheelEvent): void {
        e.preventDefault();
        const delta = e.deltaY > 0 ? -0.3 : 0.3;
        const newScale = Math.max(0.5, Math.min(5, this.zoomScale() + delta));
        this.zoomScale.set(newScale);
        if (newScale <= 1) {
            this.zoomTranslateX.set(0);
            this.zoomTranslateY.set(0);
        }
    }

    onZoomPanStart(e: MouseEvent | TouchEvent): void {
        if (this.zoomScale() <= 1) return;
        e.preventDefault();
        this.isPanning = true;
        const point = this.getEventPoint(e);
        this.panStartX = point.x;
        this.panStartY = point.y;
        this.panBaseX = this.zoomTranslateX();
        this.panBaseY = this.zoomTranslateY();
    }

    onZoomPanMove(e: MouseEvent | TouchEvent): void {
        if (!this.isPanning) return;
        e.preventDefault();
        const point = this.getEventPoint(e);
        this.zoomTranslateX.set(this.panBaseX + (point.x - this.panStartX));
        this.zoomTranslateY.set(this.panBaseY + (point.y - this.panStartY));
    }

    onZoomPanEnd(): void {
        this.isPanning = false;
    }

    // Zoom overlay swipe navigation
    private zoomTouchStartX = 0;
    private zoomSwiping = false;

    onZoomTouchStart(e: TouchEvent): void {
        if (this.zoomScale() > 1) {
            this.onZoomPanStart(e);
            return;
        }
        this.zoomTouchStartX = e.touches[0].clientX;
        this.zoomSwiping = false;
    }

    onZoomTouchMove(e: TouchEvent): void {
        if (this.zoomScale() > 1) {
            this.onZoomPanMove(e);
            return;
        }
        const dx = Math.abs(e.touches[0].clientX - this.zoomTouchStartX);
        if (dx > 10) this.zoomSwiping = true;
    }

    onZoomTouchEnd(e: TouchEvent): void {
        if (this.zoomScale() > 1) {
            this.onZoomPanEnd();
            return;
        }
        if (this.zoomSwiping) {
            const dx = e.changedTouches[0].clientX - this.zoomTouchStartX;
            if (dx < -this.SWIPE_THRESHOLD) this.next();
            else if (dx > this.SWIPE_THRESHOLD) this.prev();
        }
        this.zoomSwiping = false;
    }

    get zoomTransform(): string {
        return `translate(${this.zoomTranslateX()}px, ${this.zoomTranslateY()}px) scale(${this.zoomScale()})`;
    }

    @HostListener('document:keydown', ['$event'])
    onKeyDown(e: KeyboardEvent): void {
        if (!this.zoomOpen()) return;
        if (e.key === 'Escape') this.closeZoom();
        if (e.key === 'ArrowLeft') this.prev();
        if (e.key === 'ArrowRight') this.next();
    }

    private getEventPoint(e: MouseEvent | TouchEvent): { x: number; y: number } {
        if ('touches' in e) {
            return { x: e.touches[0].clientX, y: e.touches[0].clientY };
        }
        return { x: e.clientX, y: e.clientY };
    }
}
