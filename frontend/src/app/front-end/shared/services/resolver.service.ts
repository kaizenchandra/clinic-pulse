import {Injectable} from '@angular/core';
import {AuthenticateService} from '../services/authenticate.service';
import {ActivatedRouteSnapshot, Resolve, Router} from '@angular/router';
import {AlertService} from '@app/shared/services/alert.service';


@Injectable({
  providedIn: 'root'
})
export class ResolverService implements Resolve<any> {

  constructor(
    private authservice: AuthenticateService,
    private alertService: AlertService,
    private route: Router
  ) {
  }

  resolve(route: ActivatedRouteSnapshot) {
    return this.authservice.verifyToken(route.queryParams.token).subscribe((res: any) => {
      if (res.status != 200) {
        this.alertService.getErrorMessage(res.errors);
        this.route.navigate(['/login']);
      }
    });
  }
}
