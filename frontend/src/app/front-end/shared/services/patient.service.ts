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
export class PatientService {

  constructor(
    private http: HttpClient
  ) {
  }

  /*----------------Patient Registration Start---------------------------------------*/
  patientRegistration(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/patient/register', data, {observe: 'response'}).pipe(tap(resp => {
        return resp;
      })
    );
  }

  /*----------------Patient Registration End---------------------------------------*/

  /*----------------Patient Login Start---------------------------------------*/
  patientLogin(data): Observable<HttpResponse<Object>> {
    let hdrs = new HttpHeaders({'Content-Type': 'application/json'});
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/api/auth', data, {
      headers: hdrs,
      observe: 'response'
    }).pipe(
      tap(resp => {
        localStorage.setItem('patientUser', JSON.stringify({token: resp['body']['Authorization']}));
        return resp;
      })
    )
  }

  /*----------------Patient Login End---------------------------------------*/

  /*----------------- Update Patient Address Start-----------------------------------------------*/
  addAddress(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/patient/address', data, {observe: 'response'});
  }

  /*----------------- Update Patient Address End-----------------------------------------------*/

  /*----------------Update Patient Details Start---------------------------------------*/
  updateProfile(data): Observable<HttpResponse<Object>> {
    return this.http.put<HttpResponse<Object>>(environment.appUrl + '/patient/profile', data, {observe: 'response'}).pipe(tap(resp => {
      return resp;
    }))
  }

  /*----------------Update Patient Details End---------------------------------------*/

  // /*----------------Cancel Appointment of Patient Start---------------------------------------*/
  cancelAppoinment(data): Observable<HttpResponse<Object>> {
    let sendData = {
      eBookingId: data.eBookingId
    };
    if (data.otherReason != '' && data.purpose == 'other') {
      Object.assign(sendData, {'purpose': data.otherReason});
    } else {
      Object.assign(sendData, {'purpose': data.purpose});
    }
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/patient/cancelappointment', sendData, {observe: 'response'}).pipe(tap(resp => {
      return resp;
    }))
  }

  // /*----------------Cancel Appointment of Patient End---------------------------------------*/
}
