import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {PatientService} from '../shared/services/patient.service';
import {CustomValidators} from '../shared/custom-validators/custom-validators';
import {DoctorService} from '../shared/services/doctor.service';
import {AlertService} from '../../shared/services/alert.service';
import {SpecialityService} from '../shared/services/speciality.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {

  showTemplate: string;
  patientForm: FormGroup;
  doctorForm: FormGroup;
  licenseForm: FormGroup;
  accountType: string = '1';
  submitted = false;
  submit: boolean = false;
  licenseSubmit: boolean = false;
  file: any;
  register: string = 'Register';

  constructor(
    private formBuilder: FormBuilder,
    private router: Router,
    private patientService: PatientService,
    private doctorService: DoctorService,
    private alertService: AlertService,
    public specialityService: SpecialityService
  ) {
  }

  ngOnInit() {
    this.patientForm = this.formBuilder.group({
      firstName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      middleName: ['', [CustomValidators.removeSpaces, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      lastName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      phoneNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(16), Validators.pattern('[0-9]+')]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(16)]],
      confirmPassword: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      dob: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      gender: [null, [Validators.required, CustomValidators.removeSpaces]]
    }, {
      validator: CustomValidators.passwordMatchValidator,
    })

    this.doctorForm = this.formBuilder.group({
      firstName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      middleName: ['', [CustomValidators.removeSpaces, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      lastName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      speciality: ['', Validators.required],
      phoneNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(16), Validators.pattern('[0-9]+')]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.maxLength(16)]],
      confirmPassword: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      dob: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      gender: ['', [Validators.required]]
    }, {
      validator: CustomValidators.passwordMatchValidator,
    })

    this.licenseForm = this.formBuilder.group({
      licenceNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      npn: ['', Validators.required],
      expirationDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.expirationDate, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      image: ['', Validators.required]
    })
  }

  /*---------------Submit Patient Registration Form---------------------------------*/
  onSubmit() {
    if (this.patientForm.value.middleName == '') {
      delete (this.patientForm.value.middleName);
    }
    this.submitted = true;
    if (this.patientForm.invalid) {
      return;
    }
    this.patientService.patientRegistration(this.patientForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.alertService.getSuccessMessage('Patient registered successfully.')
          this.router.navigate(['/login']);
        } else {
          this.alertService.getErrorMessage('Something went wrong');
        }
      }
    )
  }

  /*---------------Submit Patient Registration Form End------------------------------*/

  /*---------------Show Doctor Page Two----------------------------------------------*/
  onDoctorFormSubmit() {
    if (this.doctorForm.value.middleName == '') {
      delete (this.doctorForm.value.middleName);
    }
    this.submit = true;
    if (this.doctorForm.invalid) {
      return;
    }
    this.doctorService.checkMail(this.doctorForm.value.email).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.showTemplate = 'pageTwo';
        }
      }
    )
  }

  /*---------------Show Doctor Page Two End------------------------------------------*/

  /*---------------Submit Doctor Registration Form ----------------------------------*/
  onLicenseSubmit() {
    this.licenseSubmit = true;
    if (this.licenseForm.invalid) {
      return;
    }
    if (this.file == undefined) {
      return;
    }
    let selectedTime = new Date(this.licenseForm.value.expirationDate);
    let currentDate = new Date();
    if (selectedTime <= currentDate) {
      this.alertService.getErrorMessage('Expiration date should be max than current Date');
      return;
    }
    let sendData = new FormData();
    sendData.append('firstName', this.doctorForm.value.firstName);
    sendData.append('lastName', this.doctorForm.value.lastName);
    sendData.append('email', this.doctorForm.value.email);
    sendData.append('phoneNumber', this.doctorForm.value.phoneNumber);
    sendData.append('speciality', this.doctorForm.value.speciality);
    sendData.append('password', this.doctorForm.value.password);
    sendData.append('confirmPassword', this.doctorForm.value.confirmPassword);
    sendData.append('dob', this.doctorForm.value.dob);
    sendData.append('gender', this.doctorForm.value.gender);
    if (this.doctorForm.value.middleName != undefined) {
      sendData.append('middleName', this.doctorForm.value.middleName);
    }
    sendData.append('licenceNumber', this.licenseForm.value.licenceNumber);
    sendData.append('npn', this.licenseForm.value.npn);
    sendData.append('expirationDate', this.licenseForm.value.expirationDate);
    sendData.append('licenceFile', this.file);
    this.doctorService.doctorRegistration(sendData).subscribe(
      (res: any) => {
        if (res.status == 201) {
          this.showTemplate = 'pageThree';
        } else {
          console.log(res.error)
        }
      }
    )
  }

  /*---------------Submit Doctor Registration Form End----------------------------------*/

  /*---------------Change Doctor Template Variable--------------------------------------*/
  userRole(type) {
    this.accountType = type;
    if (this.accountType == '2') {
      this.showTemplate = 'pageOne';
      this.submitted = false;
      this.patientForm.reset();
    } else {
      this.submit = false;
      this.doctorForm.reset();
    }

  }

  /*---------------Change Doctor Template Variable End----------------------------------*/

  onFileChange(event) {
    console.log(event.target.files[0])
    if (event.target.files[0].type == 'image/png' || event.target.files[0].type == 'image/jpeg' || event.target.files[0].type == 'image/jpg' || event.target.files[0].type == 'application/pdf') {
      this.file = event.target.files[0];
    } else {
      this.alertService.getErrorMessage('Please select jpg, png, jpeg or pdf file');
      this.licenseForm.patchValue({
        image: ''
      })
      return;
    }
  }
}
