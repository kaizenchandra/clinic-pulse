import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {environment} from "../../../../environments/environment";

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})
export class LocationService {

  constructor(
    private http: HttpClient
  ) {
  }

  getCountry() {
    return this.http.get(environment.appUrl + '/countries');
  }

  getState(countryCode) {
    return this.http.get(environment.appUrl + '/states/' + countryCode);
  }

  getCity(stateCode) {
    return this.http.get(environment.appUrl + '/cities/' + stateCode);
  }
}
