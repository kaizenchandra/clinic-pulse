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
export class PatientAppointmentService {

  constructor(
    private http: HttpClient
  ) {
  }

  getAppointment(appointmentType: any): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/patient/appointment/' + appointmentType, {observe: 'response'}).pipe(tap(resp => {
        return resp;
      })
    );
  }

  rating(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/appointment/rating', data, {observe: 'response'}).pipe(tap(resp => {
        console.log(resp);
        return resp;
      })
    );
  }

  feedback(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/appointment/feedback', data, {observe: 'response'}).pipe(
      tap(resp => {
        return resp;
      })
    );
  }
}
