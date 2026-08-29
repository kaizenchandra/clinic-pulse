import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {Observable} from 'rxjs';
import {tap} from 'rxjs/operators';

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})

export class DoctorAppointmentService {

  constructor(private http: HttpClient) {
  }

  /*------------------Get Doctor Appointments------------------------*/

  getAppointments(address): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/doctor/availability/' + address, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------------Delete Availability---------------------------------------*/
  deleteAvailability(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/availability/remove', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  getDetails(id): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/appointment/' + id + '/details', {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  deleteBooked(id): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/cancelappoinment/' + id, {observe: 'response'});
  }

  updateBooked(data) {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/appoinment/update', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }
}
