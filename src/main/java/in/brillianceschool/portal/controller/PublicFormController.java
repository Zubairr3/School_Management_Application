package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.AdmissionEnquiry;
import in.brillianceschool.portal.web.AdmissionTrackingForm;
import in.brillianceschool.portal.model.ContactMessage;
import in.brillianceschool.portal.service.SchoolManagementService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicFormController {

    private final SchoolManagementService school;

    public PublicFormController(SchoolManagementService school) {
        this.school = school;
    }

    @PostMapping("/admissions/apply")
    public String apply(
            @Valid @ModelAttribute("admissionEnquiry") AdmissionEnquiry enquiry,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("page", "admissions");
            model.addAttribute("admissionTrackingForm", new AdmissionTrackingForm());
            return "admissions";
        }
        AdmissionEnquiry saved = school.submitAdmission(enquiry);
        redirect.addFlashAttribute("successMessage", "Your admission enquiry has been sent to the school office.");
        redirect.addFlashAttribute("trackingCode", saved.getReferenceCode());
        return "redirect:/admissions";
    }

    @PostMapping("/admissions/track")
    public String trackAdmission(
            @Valid @ModelAttribute("admissionTrackingForm") AdmissionTrackingForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("page", "admissions");
            model.addAttribute("admissionEnquiry", new AdmissionEnquiry());
            model.addAttribute("trackingError", "Enter a valid reference code and 10-digit mobile number.");
            return "admissions";
        }
        var tracked = school.trackAdmission(form.getReferenceCode(), form.getMobileNumber());
        if (tracked.isPresent()) {
            redirect.addFlashAttribute("trackedEnquiry", tracked.get());
        } else {
            redirect.addFlashAttribute("trackingError",
                    "No matching enquiry was found. Check the reference code and mobile number.");
        }
        return "redirect:/admissions";
    }

    @PostMapping({"/contact/submit", "/contact/send"})
    public String contact(
            @Valid @ModelAttribute("contactMessage") ContactMessage message,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("page", "contact");
            model.addAttribute("errorMessage", "Please check your name, 10-digit Indian mobile number, and message.");
            return "contact";
        }
        school.submitContact(message);
        String msg = "Your message has been sent to the school office.";
        redirect.addFlashAttribute("successMessage", msg);
        redirect.addFlashAttribute("contactSuccess", msg);
        return "redirect:/contact";
    }
}