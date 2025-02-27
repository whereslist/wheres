import {Component, Input} from '@angular/core';
import {Observable} from "rxjs";

@Component({
  selector: 'profile-post-list',
  standalone: true,
  imports: [],
  templateUrl: './profile-post-list.component.html',
  styleUrl: './profile-post-list.component.css'
})
export class ProfilePostListComponent {
  @Input() fetchData!: (aliasName: string) => (Observable<any> | null);
}
