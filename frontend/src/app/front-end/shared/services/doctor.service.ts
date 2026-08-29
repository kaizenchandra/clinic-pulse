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

export class DoctorService {

  constructor(
    private http: HttpClient
  ) {
  }

  /*----------------Doctor Registration Start---------------------------------------*/

  doctorRegistration(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/register', data, {observe: 'response'}).pipe(tap(resp => {
        return resp;
      })
    );
  }

  /*----------------Doctor Registration End---------------------------------------*/

  /*----------------Get Doctor Details Start---------------------------------------*/

  doctorDetails() {
    return this.http.get(environment.appUrl + '/doctor', {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------Get Doctor Details End---------------------------------------*/

  /*----------------Update Doctor Details Start---------------------------------------*/

  updateProfile(data): Observable<HttpResponse<Object>> {
    return this.http.put<HttpResponse<Object>>(environment.appUrl + '/doctor/profile', data, {observe: 'response'}).pipe(tap(resp => {
      return resp;
    }))
  }

  /*----------------Update Doctor Details End---------------------------------------*/

  updateContact(data): Observable<HttpResponse<Object>> {
    return this.http.put<HttpResponse<Object>>(environment.appUrl + '/doctor/contacts', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------Update Doctor Certificate Start---------------------------------------*/
  updateCertificate(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/certificate', data, {observe: 'response'}).pipe((tap(resp => {
        return resp;
      }))
    );
  }

  /*----------------Update Doctor Certificate End---------------------------------------*/

  /*----------------Update Doctor Education Details-------------------------------------*/

  updateEducation(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/education', data, {observe: 'response'});
  }

  /*----------------Update Doctor Education Details End--------------------------------*/

  /*----------------Get Doctor By Id--------------------------------*/

  getDoctorById(id): Observable<HttpResponse<Object>> {
    return this.http.get<HttpResponse<Object>>(environment.appUrl + '/doctor-details/' + id, {observe: 'response'});
  }

  /*----------------Get Doctor By Id End--------------------------------*/

  /*----------------Delete Doctor Certificate Start--------------------------------*/

  deleteCertificate(id): Observable<HttpResponse<Object>> {
    return this.http.delete<HttpResponse<Object>>(environment.appUrl + '/doctor/certificate/' + id, {observe: 'response'});
  }

  /*----------------Delete Doctor Certificate End--------------------------------*/

  /*----------------Delete Doctor Education Start--------------------------------*/

  deleteEducation(id): Observable<HttpResponse<Object>> {
    return this.http.delete<HttpResponse<Object>>(environment.appUrl + '/doctor/education/' + id, {observe: 'response'});
  }

  /*----------------Delete Doctor Education End--------------------------------*/

  /*----------------- Update Doctor Address Start-----------------------------------------------*/
  addAddress(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/doctor_address', data, {observe: 'response'});
  }

  /*----------------- Update Doctor Address End-----------------------------------------------*/

  /*----------------- Set Primary Doctor Address Start-----------------------------------------------*/

  setAddress(id): Observable<HttpResponse<Object>> {
    return this.http.put<HttpResponse<Object>>(environment.appUrl + '/doctor/doctor_address/' + id, httpOptions, {observe: 'response'}).pipe((tap(resp => {
        return resp;
      }))
    );
  }

  /*----------------- Set Primary Doctor Address End-----------------------------------------------*/

  /*----------------- Set Doctor Profile Image Start-----------------------------------------------*/

  uploadImage(image: any): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/user/uploadimage', image, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------- Set Doctor Profile Image End ----------------------------------------------*/

  /*----------------- Get Doctor Availability Start-----------------------------------------------*/

  doctorAvailability(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/doctor/availability', data, {observe: 'response'});
  }

  /*----------------- Get Doctor Availability End-----------------------------------------------*/

  checkMail(data) {
    console.log(data)
    return this.http.post(environment.appUrl + '/validate/email', {email: data}, {observe: 'response'})
  }
}
