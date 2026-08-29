import {Injectable} from '@angular/core';
import {HttpClient, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {Observable} from 'rxjs';
import {AuthenticateService} from './authenticate.service';

@Injectable({
  providedIn: 'root'
})

export class GeocoderService {

  constructor(private http: HttpClient, private patientService: AuthenticateService) {
  }

  getLocation(data): Observable<HttpResponse<Object>> {
    // &components=postal_code:97403
    // return this.http.get<HttpResponse<Object>>('https://maps.googleapis.com/maps/api/geocode/json?address=' + data.addressLineOne + data.addressLineTwo + '&key=' + environment.mapAPI, {observe: 'response'});
    return this.http.get<HttpResponse<Object>>('https://maps.googleapis.com/maps/api/geocode/json?&components=postal_code:' + data.zipcode + '&key=' + environment.mapAPI, {observe: 'response'});
  }

  getZipLocation(data): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>('https://maps.googleapis.com/maps/api/geocode/json?&components=postal_code:' + data + '&key=' + environment.mapAPI, {observe: 'response'});
  }
}
