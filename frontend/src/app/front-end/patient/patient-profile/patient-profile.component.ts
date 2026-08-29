import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CustomValidators} from '../../shared/custom-validators/custom-validators';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {PatientService} from '../../shared/services/patient.service';
import {AlertService} from '../../../shared/services/alert.service';
import {DoctorService} from '../../shared/services/doctor.service';
import {LocationService} from '../../shared/services/location.service';
import {GeocoderService} from '../../shared/services/geocoder.service';


@Component({
  selector: 'app-patient-profile',
  templateUrl: './patient-profile.component.html',
  styleUrls: ['./patient-profile.component.css']
})
export class PatientProfileComponent implements OnInit {

  patientForm: FormGroup;
  addressForm: FormGroup;
  submitted: boolean = false;
  selectedImage: any;
  addressSubmit: boolean = false;
  editAddresses: boolean = false;
  states: Array<Object> = [];
  countries: Array<Object> = [];
  cities: Array<Object> = [];
  addresses = [];

  constructor(
    private formBuilder: FormBuilder,
    private authenticateService: AuthenticateService,
    private patientService: PatientService,
    private locationService: LocationService,
    private alertService: AlertService,
    private doctorService: DoctorService,
    private geocoderService: GeocoderService,
  ) {
  }

  ngOnInit() {
    this.patientForm = this.formBuilder.group({
      image: ['', Validators.required],
      firstName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      middleName: ['', CustomValidators.removeSpaces],
      lastName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      phoneNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace, Validators.minLength(10), Validators.maxLength(16), Validators.pattern('[0-9]+')]],
      dob: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      // gender: [null, [Validators.required, CustomValidators.removeSpaces]]
    });
    this.addressForm = this.formBuilder.group({
      address: [''],
      addressLineOne: ['', [Validators.required, Validators.maxLength(60)]],
      addressLineTwo: ['', [Validators.maxLength(60)]],
      country: ['', Validators.required],
      state: ['', Validators.required],
      cityeId: ['', Validators.required],
      zipcode: ['', [Validators.required, Validators.pattern('[0-9]+'), Validators.maxLength(8)]]
    });
    this.locationService.getCountry().subscribe(
      (res: any) => {
        this.countries = res;
      }
    )
    this.getPatientInfo();
  }

  //get patient info
  getPatientInfo() {
    this.authenticateService.getPatientInfo().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.authenticateService.patientDetails = res.body;
          this.patientForm.patchValue({
            firstName: res.body.profile.firstName,
            middleName: res.body.profile.middleName,
            lastName: res.body.profile.lastName,
            email: res.body.profile.email,
            phoneNumber: res.body.profile.phoneNumber,
            dob: res.body.profile.dob,
          });
          if (res.body.address) {
            this.addresses = [];
            this.addresses.push(res.body.address);
          }
        }
      });
  }

  // select Profile image of patient
  profileImage(event) {
    console.log(event);
    if (event.target.files && event.target.files.length > 0) {
      if (event.target.files[0].type == 'image/png' || event.target.files[0].type == 'image/jpeg' || event.target.files[0].type == 'image/jpg') {
        this.selectedImage = event.target.files[0];
      } else {
        this.alertService.getErrorMessage('Please choose png, jpeg or jpg file format');
        this.patientForm.patchValue({
          image: ''
        })
        return;
      }
    }
  }

  // update patient profile
  onSubmit() {
    this.submitted = true;
    if (this.patientForm.value.middleName == '') {
      delete (this.patientForm.value.middleName);
    }
    if (this.patientForm.invalid) {
      return;
    }
    if (this.selectedImage == undefined) {
      return;
    }
    this.patientService.updateProfile(this.patientForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          let formData = new FormData();
          formData.append('image', this.selectedImage);
          this.doctorService.uploadImage(formData).subscribe((res: any) => {
            this.alertService.getSuccessMessage('Profile updated successfully');
            this.getPatientInfo();
          })
        } else {
          this.alertService.getErrorMessage('Profile not updated');
        }
      }
    )
  }

  // add or update address
  onAddressSubmit() {
    if (this.addresses.length == 1 && !this.editAddresses) {
      this.alertService.getErrorMessage('You can not add more than one address');
      return;
    }
    this.addressSubmit = true;
    if (this.addressForm.invalid) {
      return;
    }
    this.patientService.addAddress(this.addressForm.value).subscribe(
      (res: any) => {
        if (res.status == 200) {
          console.log(res);
          this.alertService.getSuccessMessage('Address updated successfully');
          this.addressForm.reset();
          this.editAddresses = false;
          this.addressSubmit = false;
          this.getPatientInfo();
        }
      }
    )
  }

  // get states
  getStates(country) {
    this.locationService.getState(country).subscribe(
      (res: any) => {
        this.states = res;
      }
    )
  }

  // get cities
  getCities(state) {
    this.addressForm.patchValue({
      cityeId: ''
    })
    this.locationService.getCity(state).subscribe(
      (res: any) => {
        this.cities = res;
      }
    )
  }


  // edit address of patient
  editAddress(address) {
    this.getStates(address.countryCode);
    this.getCities(address.stateCode);
    this.addressForm.patchValue({
      address: address.address,
      addressLineOne: address.addressLineOne,
      addressLineTwo: address.addressLineTwo,
      country: address.countryCode,
      state: address.stateCode,
      cityeId: address.cityeId,
      zipcode: address.zipcode,
    });
    this.editAddresses = true;
  }

  // Reset Data on tab change
  tabData() {
    this.addressForm.reset();
    this.editAddresses = false;
  }
}
