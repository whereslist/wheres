import {Component, inject, Input, OnInit} from '@angular/core';
import {NgOptimizedImage, NgStyle} from "@angular/common";
import {MatBottomSheet} from "@angular/material/bottom-sheet";
import {PhotoUploadComponent} from "../../../shared/feature/photo-upload/photo-upload.component";

@Component({
  selector: 'avatar',
  standalone: true,
  imports: [
    NgOptimizedImage,
    NgStyle
  ],
  templateUrl: './avatar.component.html',
  styleUrl: './avatar.component.css'
})
export class AvatarComponent implements OnInit {

  @Input() name: string = '';
  @Input() photoUrl?: string = '';
  @Input() mode?: string = 'view';
  @Input() width: string = '250px';
  @Input() height: string = '250px';
  @Input() borderRadius: string = '10px';

  public firstLetter: string = '';
  public computedFontSize: string = '';

  private fontSize: string = '144px';
  private bottomSheet: MatBottomSheet = inject(MatBottomSheet);


  ngOnInit(): void {
    this.firstLetter = this.getFirstLetter(this.name);
    this.computedFontSize = this.getFontSize();
  }

  public getFirstLetter(name: string | undefined): string {
    if (!name) return '';
    return name.charAt(0).toUpperCase();
  }

  public getFontSize(): string {
    if (this.borderRadius == '50%') {
      return '18px';
    } else {
      return this.fontSize;
    }
  }

}
