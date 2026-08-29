import {Injectable} from '@angular/core';
import {AuthenticateService} from '../../front-end/shared/services/authenticate.service';

@Injectable({
  providedIn: 'root'
})
export class AppService {

  constructor() {
  }

  public use(authService: AuthenticateService): Promise<{}> {
    return new Promise<{}>((resolve, reject) => {
      let userCount = 0;
      let userRole = JSON.parse(localStorage.getItem('role'));
      if (localStorage.getItem('currentUser') && userRole.role == 'DOCTOR') {
        userCount++;
        authService.getDoctorInfo().subscribe(
          res => {
            resolve("Done"),
              authService.doctorDetails = res.body;
          },
          err => resolve("Done")
        );
      } else {
        if (localStorage.getItem('currentUser') && userRole.role == 'PATIENT') {
          userCount++;
          authService.getPatientInfo().subscribe(
            res => {
              resolve("Done"),
                authService.patientDetails = res.body
            },
            err => resolve("Done")
          );
        }
      }

      if (userCount == 0) {
        // console.log("Outsize done-- no may be one loggedin")
        resolve("Done");
      }
    });
  }
}
