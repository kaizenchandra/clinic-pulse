import {Injectable} from '@angular/core';
import {HttpClient, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class InsuranceService {

  insurances = [];

  constructor(private http: HttpClient) {
  }

  getInsurance(): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/insurances', {observe: 'response'});
  }

  postInsurance(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/insurances', data, {observe: 'response'});
  }
}
