package com.synechisveltiosi.clinicpulse.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Service
@ConditionalOnProperty(name = "verification.sms.provider", havingValue = "twilio")
public class TwilioSmsService implements SmsService {
    private final RestClient client;
    private final String accountSid;
    private final String from;

    public TwilioSmsService(RestClient.Builder builder,
            @Value("${verification.sms.twilio.account-sid}") String accountSid,
            @Value("${verification.sms.twilio.auth-token}") String token,
            @Value("${verification.sms.twilio.from}") String from) {
        this.accountSid = accountSid;
        this.from = from;
        this.client = builder.baseUrl("https://api.twilio.com")
                .defaultHeaders(headers -> headers.setBasicAuth(accountSid, token)).build();
    }

    @Override
    public void sendOtp(String mobileNumber, String otp, long validMinutes) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("To", mobileNumber);
        form.add("From", from);
        form.add("Body", "Your Clinic Pulse verification code is " + otp
                + ". It expires in " + validMinutes + " minutes.");
        client.post().uri("/2010-04-01/Accounts/{sid}/Messages.json", accountSid)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().toBodilessEntity();
    }
}
