import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {FrontEndComponent} from './front-end.component';
import {HomeComponent} from './home/home.component';
import {LoginComponent} from './login/login.component';
import {RegisterComponent} from './register/register.component';
import {PasswordGuard} from './shared/guard/password-guard';
import {ForgotPasswordComponent} from './forgot-password/forgot-password.component';
import {ResetPasswordComponent} from './reset-password/reset-password.component';
import {ChangePasswordComponent} from './change-password/change-password.component';
import {ResolverService} from './shared/services/resolver.service';
import {PrivacyPolicyComponent} from './components/privacy-policy/privacy-policy.component';
import {TermsComponent} from './components/terms/terms.component';

const routes: Routes = [
  {
    path: '', component: FrontEndComponent, children: [
      {path: '', pathMatch: 'full', redirectTo: 'home'},
      {path: 'home', component: HomeComponent},
      {path: 'login', component: LoginComponent},
      {path: 'register', component: RegisterComponent},
      {path: 'forgot-password', component: ForgotPasswordComponent},
      {path: 'reset-password', component: ResetPasswordComponent, resolve: {verifyToken: ResolverService}},
      {path: 'change-password', component: ChangePasswordComponent, canActivate: [PasswordGuard]},
      {path: '', loadChildren: './doctor/doctor.module#DoctorModule'},
      {path: 'patient', loadChildren: './patient/patient.module#PatientModule'},
      {path: 'privacy-policy', component: PrivacyPolicyComponent},
      {path: 'terms-condition', component: TermsComponent},
      {path: '**', component: HomeComponent},
    ]
  },

];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class FrontEndRoutingModule {
}
