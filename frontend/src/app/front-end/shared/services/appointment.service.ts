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
export class AppointmentService {

  constructor(
    private http: HttpClient
  ) {
  }

  bookAppointment(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/patient/bookappointment', data, {observe: 'response'});
  }

  getAppointment(): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/patient/appointment', {observe: 'response'});
  }
}
