package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.AdmissionEnquiry;
import in.brillianceschool.portal.model.ContactMessage;
import in.brillianceschool.portal.service.SchoolManagementService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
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
            return "admissions";
        }
        school.submitAdmission(enquiry);
        redirect.addFlashAttribute("successMessage", "Your admission enquiry has been sent to the school office.");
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