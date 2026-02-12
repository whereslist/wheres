// typescript
import { Component, Input, forwardRef, inject } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TranslateService } from '@ngx-translate/core';


@Component({
  selector: 'app-star-rating-input',
  imports: [MatIconModule],
  templateUrl: './star-rating-input.component.html',
  styleUrls: ['./star-rating-input.component.css'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => StarRatingInputComponent),
      multi: true
    }
  ]
})
export class StarRatingInputComponent implements ControlValueAccessor {
  // Backend expects 1..5
  @Input() maxRating: number = 5; // Changed maxRating to 5

  // Stored in backend scale (1..5). 0 means empty.
  rating: number = 0;

  // hovered display value in 0..5 (0.5 steps). 0 means no hover.
  hoveredDisplay: number = 0;

  private translate = inject(TranslateService);

  // Visible stars always 5
  get ratingArray(): number[] {
    return Array(5).fill(0).map((_, i) => i + 1);
  }

  get displayRating(): number {
    return this.rating || 0; // displayRating is now directly the rating (1-5)
  }

  getLabel(value: number): string {
    if (!value || value <= 0) return '';
    const rounded = Math.round(value);
    switch (rounded) {
      case 1:
        return this.translate.instant('rating.veryBad');
      case 2:
        return this.translate.instant('rating.bad');
      case 3:
        return this.translate.instant('rating.regular');
      case 4:
        return this.translate.instant('rating.veryGood');
      case 5:
        return this.translate.instant('rating.excellent');
      default:
        return '';
    }
  }

  // ControlValueAccessor callbacks
  onChange: (value: number) => void = () => { };
  onTouched: () => void = () => { };

  writeValue(value: number): void {
    this.rating = value || 0;
  }

  registerOnChange(fn: (value: number) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  // Hover: detect half/full based on mouse position within the icon
  onHover(event: MouseEvent, star: number): void {
    const target = event.currentTarget as HTMLElement;
    if (!target) return;
    const rect = target.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const isHalf = x < rect.width / 2;
    this.hoveredDisplay = isHalf ? star - 0.5 : star;
  }

  onHoverOut(): void {
    this.hoveredDisplay = 0;
  }

  // Click: compute display value (0.5 steps) and convert to backend (1..5)
  onRateFromEvent(event: MouseEvent, star: number): void {
    const target = event.currentTarget as HTMLElement;
    if (!target) return;
    const rect = target.getBoundingClientRect();
    const x = event.clientX - rect.left;
    const isHalf = x < rect.width / 2;
    const display = isHalf ? star - 0.5 : star;
    const backendValue = display; this.rating = backendValue;
    this.onChange(this.rating);
    this.onTouched();
  }

  // Decide which icon to show for a given star index (1..5)
  getIcon(index: number): string {
    const current = this.hoveredDisplay > 0 ? this.hoveredDisplay : this.displayRating;
    if (index <= current) {
      return 'star';
    }
    if (index - current <= 0.5) {
      return 'star_half';
    }
    return 'star_outline';
  }
}
