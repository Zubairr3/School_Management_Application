package in.brillianceschool.portal.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AdmissionEnquiryValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void acceptsTenDigitIndianMobileNumber() {
        AdmissionEnquiry enquiry = validEnquiry("9876543210");

        assertTrue(validator.validate(enquiry).isEmpty());
    }

    @Test
    void rejectsMobileNumbersOutsideIndianMobilePattern() {
        AdmissionEnquiry enquiry = validEnquiry("5876543210");

        assertTrue(validator.validate(enquiry).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("mobileNumber")));
    }

    private AdmissionEnquiry validEnquiry(String phoneNumber) {
        AdmissionEnquiry enquiry = new AdmissionEnquiry();
        enquiry.setStudentName("Kavya Reddy");
        enquiry.setGradeApplying("Primary");
        enquiry.setParentName("Sita Reddy");
        enquiry.setMobileNumber(phoneNumber);
        return enquiry;
    }
}