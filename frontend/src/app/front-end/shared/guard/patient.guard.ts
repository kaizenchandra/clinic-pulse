import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot} from '@angular/router';

@Injectable()

export class PatientGuard implements CanActivate {

  constructor(private router: Router) {
  }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    let userRole = JSON.parse(localStorage.getItem('role'));
    if (localStorage.getItem('currentUser') && userRole.role == 'PATIENT') {
      return true;
    } else {
      this.router.navigate(['/login'])
      return false;
    }
  }
}
