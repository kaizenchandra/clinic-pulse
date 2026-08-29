import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot} from '@angular/router';

@Injectable()
export class PasswordGuard implements CanActivate {

  constructor(private router: Router) {
  }

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot) {
    let userRole = JSON.parse(localStorage.getItem('role'));
    if (localStorage.getItem('currentUser') && ((userRole.role == 'DOCTOR') || (userRole.role == 'PATIENT'))) {
      return true;
    } else {
      this.router.navigate(['/login'])
      return false;
    }
  }
}
