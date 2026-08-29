import {Injectable} from '@angular/core';
import {HttpClient, HttpHeaders, HttpResponse} from '@angular/common/http';
import {environment} from "../../../../environments/environment";
import {BehaviorSubject, Observable} from 'rxjs';
import {tap} from 'rxjs/operators';

const httpOptions = {
  headers: new HttpHeaders({'Content-Type': 'application/json'})
};

@Injectable({
  providedIn: 'root'
})
export class AuthenticateService {

  doctorDetails: Object;
  patientDetails: Object;
  private loggedIn: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(
    private http: HttpClient
  ) {
  }

  /*----------Get user logged in or not------------------------------*/
  get isLoggedIn() {
    return this.loggedIn.asObservable(); // {2}
  }

  /*----------------------- Login Start--------------------------------------------*/

  login(data): Observable<HttpResponse<Object>> {
    let headers = new HttpHeaders({'Content-Type': 'application/json'});
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/api/auth', data, {
      headers: headers,
      observe: 'response'
    }).pipe(
      (tap(
        (resp => {
          localStorage.setItem('currentUser', JSON.stringify({token: resp['body']['Authorization']}));
          localStorage.setItem('role', JSON.stringify({role: resp['body']['role']}));
          this.loggedIn.next(true);
          return resp;
        })
      ))
    )
  }

  /*--------------------------- Login End--------------------------------------------*/

  /*-----------------------------Facebook Login Start--------------------------------------*/
  // facebookLogin(){
  //     return this.http.post<HttpResponse<Object>>(environment.appUrl + '')
  // }
  /*-----------------------------Facebook Login End----------------------------------------*/

  /*-----------------------------Google Login Start--------------------------------------*/
  socialLogin(sendData) {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/oidc/login', sendData, {observe: 'response'}).pipe(tap(
      resp => {
        localStorage.setItem('currentUser', JSON.stringify({token: resp['body']['Authorization']}));
        localStorage.setItem('role', JSON.stringify({role: resp['body']['role']}));
        this.loggedIn.next(true);
        return resp;
      }))
  }

  /*-----------------------------Google Login End--------------------------------------*/

  /*----------------Get Doctor Details Start---------------------------------------*/

  getDoctorInfo() {
    return this.http.get(environment.appUrl + '/doctor', {observe: 'response'}).pipe(
      (tap(resp => {
        this.loggedIn.next(true);
        return resp;
      }))
    )
  }

  /*----------------Get Doctor Details End---------------------------------------*/

  /*----------------Get Patient Details Start---------------------------------------*/

  getPatientInfo() {
    return this.http.get(environment.appUrl + '/patient', {observe: 'response'}).pipe(
      (tap(resp => {
        this.loggedIn.next(true);
        return resp;
      }))
    )
  }

  /*----------------Get Patient Details End---------------------------------------*/

  /*----------------Logout Start---------------------------------------*/

  logout() {
    this.loggedIn.next(false); // change loggedIn User behaviour
    localStorage.removeItem('currentUser');
    localStorage.removeItem('role');
    this.doctorDetails = '';
    this.patientDetails = '';
  }

  /*----------------Logout End---------------------------------------*/


  /*----------------Forgot user Password Start---------------------------------------*/

  forgotPassword(data) {
    return this.http.post(environment.appUrl + '/user/forgotpassword', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------Forgot user Password End---------------------------------------*/

  /*----------------user token verification Start---------------------------------------*/

  verifyToken(data) {
    return this.http.post(environment.appUrl + '/user/password/verifytoken', {token: data}, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------user token verification End---------------------------------------*/

  /*----------------Reset user Password Start---------------------------------------*/

  resetPassword(data) {
    return this.http.post(environment.appUrl + '/user/resetPassword', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------Reset user Password End---------------------------------------*/

  /*----------------Update user Password Start---------------------------------------*/

  changePassword(data) {
    return this.http.post(environment.appUrl + '/user/updatePassword', data, {observe: 'response'}).pipe(
      (tap(resp => {
        return resp;
      }))
    )
  }

  /*----------------Update user Password End---------------------------------------*/

  /*----------------Book Appointment of Patient Start---------------------------------------*/
  bookAppointment(data): Observable<HttpResponse<Object>> {
    return this.http.post<HttpResponse<Object>>(environment.appUrl + '/guestuser/appointment', data, {observe: 'response'}).pipe(
      tap(
        resp => {
          localStorage.setItem('currentUser', JSON.stringify({token: resp['body']['Authorization']}));
          localStorage.setItem('role', JSON.stringify({role: 'PATIENT'}));
          this.loggedIn.next(true);
          return resp;
        }
      )
    )
  }

  /*----------------Book Appointment of Patient End---------------------------------------*/

  socialBookAppointment(data): Observable<HttpResponse<Object>> {
    return this.http.post(environment.appUrl + '/oidc/login/guestpatient', data, {observe: 'response'}).pipe(
      tap(
        resp => {
          localStorage.setItem('currentUser', JSON.stringify({token: resp['body']['Authorization']}));
          localStorage.setItem('role', JSON.stringify({role: 'PATIENT'}));
          this.loggedIn.next(true);
          return resp;
        }
      )
    )
  }
}
