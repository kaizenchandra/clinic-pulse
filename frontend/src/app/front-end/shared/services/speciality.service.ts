import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {Observable} from 'rxjs';

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})
export class SpecialityService {

  specialities = [];

  constructor(private http: HttpClient) {
  }

  getSpeciality(): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/specialities', {observe: 'response'});
  }
}
