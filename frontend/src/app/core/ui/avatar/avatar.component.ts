import { Component, Input, OnInit } from '@angular/core';
import { NgOptimizedImage, NgStyle } from '@angular/common';

@Component({
  selector: 'app-avatar',
  imports: [NgOptimizedImage, NgStyle],
  templateUrl: './avatar.component.html',
  styleUrl: './avatar.component.css'
})
export class AvatarComponent implements OnInit {
  @Input() name: string | null | undefined = '';
  @Input() photoUrl?: string | null | undefined = '';
  @Input() mode?: string = 'view';
  @Input() width: string = '250px';
  @Input() height: string = '250px';
  @Input() borderRadius: string = '10px';

  public firstLetter: string = '';
  public computedFontSize: string = '';
  public computedColor: string = '#f99c57';

  private readonly PALETTE: string[] = [
    '#f99c57',
    '#ffb780',
    '#ff8a3d',
    '#ff6f3c',
    '#ffcc9a',

    '#ff7a2d',
    '#ff8c42',
    '#ff9e56',
    '#ffb86b',
    '#ffd2a6',

    '#ffd166',
    '#fff4ec',
    '#ffead6',
    '#ffd2a6',
    '#ffc089',
    '#ffd7b5',
    '#c6f6d5'
  ];

  private colorCache: Record<string, string> = {};

  ngOnInit(): void {
    this.firstLetter = this.getFirstLetter(this.name);
    this.computedFontSize = this.getFontSize();
    this.computedColor = this.getColorForChar(this.firstLetter);
  }

  public getFirstLetter(name: string | null | undefined): string {
    if (!name) return '';
    // trim and return the first unicode codepoint (handles non-latin)
    const s = name.trim();
    if (!s) return '';
    const cp = Array.from(s)[0]; // spreads by unicode codepoints
    return cp.toUpperCase();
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

  // O(1) deterministic mapping from a unicode char to a color from PALETTE
  private getColorForChar(ch: string): string {
    if (!ch) return '#bdbdbd'; // neutral grey for empty
    if (this.colorCache[ch]) return this.colorCache[ch];

    // get first code point
    const cp = ch.codePointAt(0) || 0;

    // multiplicative hashing (fast, deterministic, spreads bits)
    const hash = (cp * 2654435761) >>> 0; // Knuth's multiplicative constant
    const idx = hash % this.PALETTE.length;

    const color = this.PALETTE[idx];
    this.colorCache[ch] = color;
    return color;
  }
}
