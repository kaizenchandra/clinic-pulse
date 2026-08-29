import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree} from '@angular/router';
import {Observable} from 'rxjs';
import {AlertService} from '../../../shared/services/alert.service';

@Injectable({
  providedIn: 'root'
})

export class GuestGuard implements CanActivate {

  constructor(private router: Router, private alertService: AlertService) {
  }

  canActivate(
    next: ActivatedRouteSnapshot,
    state: RouterStateSnapshot): Observable<boolean | UrlTree> | Promise<boolean | UrlTree> | boolean | UrlTree {
    let userRole = JSON.parse(localStorage.getItem('role'));
    if ((localStorage.getItem('currentUser') && (userRole.role == 'PATIENT')) || userRole == null) {
      return true;
    } else {
      this.alertService.getErrorMessage('You are not allowed to access this area');
      return false;
    }
  }

}
