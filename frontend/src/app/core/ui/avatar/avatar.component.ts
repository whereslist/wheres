import {Component, Input, OnInit} from '@angular/core';
import {NgOptimizedImage, NgStyle} from "@angular/common";

@Component({
  selector: 'app-avatar',
  imports: [
    NgOptimizedImage,
    NgStyle
  ],
  templateUrl: './avatar.component.html',
  styleUrl: './avatar.component.css'
})
export class AvatarComponent implements OnInit {

  @Input() name: string | null = '';
  @Input() photoUrl?: string | null = '';
  @Input() mode?: string = 'view';
  @Input() width: string = '250px';
  @Input() height: string = '250px';
  @Input() borderRadius: string = '10px';

  public firstLetter: string = '';
  public computedFontSize: string = '';

  ngOnInit(): void {
    this.firstLetter = this.getFirstLetter(this.name);
    this.computedFontSize = this.getFontSize();
  }

  public getFirstLetter(name: string | null): string {
    if (!name) return '';
    return name.charAt(0).toUpperCase();
  }

  public getFontSize(): string {
    const parsePx = (v?: string) => {
      if (!v) return NaN;
      const n = parseFloat(v);
      return Number.isFinite(n) ? n : NaN;
    };

    const w = parsePx(this.width);
    const h = parsePx(this.height);
    const base = Number.isFinite(w) && Number.isFinite(h) ? Math.min(w, h) : 250;
    const ratio = this.borderRadius === '50%' ? 0.35 : 0.5;
    const size = Math.max(12, Math.round(base * ratio));
    return `${size}px`;
  }

}
