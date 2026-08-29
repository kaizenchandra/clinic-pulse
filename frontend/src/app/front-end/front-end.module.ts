import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {NgbModule} from '@ng-bootstrap/ng-bootstrap';
import {FrontEndRoutingModule} from './front-end-routing.module';
import {FrontEndComponent} from './front-end.component';
import {HeaderComponent} from './components/header/header.component';
import {HomeComponent} from './home/home.component';
import {FooterComponent} from './components/footer/footer.component';
import {BannerComponent} from './components/banner/banner.component';
import {TestimonialComponent} from './components/testimonial/testimonial.component';
import {LoginComponent} from './login/login.component';
import {RegisterComponent} from './register/register.component';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PatientGuard} from './shared/guard/patient.guard';
import {AuthGuard} from './shared/guard/auth-guard';
import {BannerSectionComponent} from './components/banner-section/banner-section.component';
import {PasswordGuard} from './shared/guard/password-guard';
import {ForgotPasswordComponent} from './forgot-password/forgot-password.component';
import {ResetPasswordComponent} from './reset-password/reset-password.component';
import {ChangePasswordComponent} from './change-password/change-password.component';
import {SpinnerModule} from './spinner/spinner.module';
import {PrivacyPolicyComponent} from './components/privacy-policy/privacy-policy.component';
import {TermsComponent} from './components/terms/terms.component';

// import { BsDatepickerModule } from 'ngx-bootstrap/datepicker';

@NgModule({
  declarations: [
    FrontEndComponent,
    HeaderComponent,
    HomeComponent,
    FooterComponent,
    BannerComponent,
    TestimonialComponent,
    LoginComponent,
    RegisterComponent,
    BannerSectionComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent,
    ChangePasswordComponent,
    PrivacyPolicyComponent,
    TermsComponent,
  ],
  imports: [
    CommonModule,
    FrontEndRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    SpinnerModule,
    NgbModule,
    // BsDatepickerModule
  ],
  providers: [
    PatientGuard,
    AuthGuard,
    PasswordGuard
  ],
})
export class FrontEndModule {
}
