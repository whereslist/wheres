import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {environment} from 'src/environments/environment';

@Injectable({providedIn: 'root'})
export class AddressService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

}
