import { AfterViewChecked, Component, ElementRef, inject, Input, NgZone, OnDestroy, signal, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';

import { ProfileTeethComponent } from "../profile-teeth/profile-teeth.component";
import { ProfileData } from "../../data-access/model/profile-data";
import { ProfileConfigModel } from "../../data-access/model/profile-config.model";
import { ProfileTooth } from "../../data-access/model/profile-tooth.enum";
import { ProfileStateService } from "../../data-access/profile-state.service";
import { ProfileFaceComponent } from "../profile-face/profile-face.component";
import { ProfileHeaderComponent } from "../profile-header/profile-header.component";

@Component({
  selector: 'app-profile',
  imports: [
    CommonModule,
    MatIconModule,
    ProfileFaceComponent,
    ProfileHeaderComponent,
    ProfileTeethComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements AfterViewChecked, OnDestroy {

  @Input() fetchData!: ProfileData;
  @Input() config!: ProfileConfigModel;

  public state = inject(ProfileStateService);
  private zone = inject(NgZone);

  showStickyHeader = signal<boolean>(false);

  @ViewChild('stickyTrigger') stickyTrigger?: ElementRef;
  private observerSetUp = false;
  private observer?: IntersectionObserver;

  get activePanel(): ProfileTooth | null {
    return this.state.activePanel();
  }

  onPanelSelected(panel: ProfileTooth) {
    this.state.selectPanel(panel);
  }

  ngAfterViewChecked(): void {
    if (!this.observerSetUp && this.stickyTrigger) {
      this.observerSetUp = true;
      this.observer = new IntersectionObserver(
        ([entry]) => {
          // Only show if sentinel is not visible AND scrolled past the top (not just below fold)
          const isScrolledPast = !entry.isIntersecting && entry.boundingClientRect.top < 0;
          this.zone.run(() => this.showStickyHeader.set(isScrolledPast));
        },
        { threshold: 0 }
      );
      this.observer.observe(this.stickyTrigger.nativeElement);
    }
  }

  ngOnDestroy(): void {
    this.observer?.disconnect();
  }
}
