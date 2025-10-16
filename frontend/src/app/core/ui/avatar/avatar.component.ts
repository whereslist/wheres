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
  @Input() fontSize?: string = '144px';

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
    if (this.borderRadius == '50%') {
      return '18px';
    } else {
      return this.fontSize!;
    }
  }

}
