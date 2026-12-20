package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.AnnouncementCategory;
import in.brillianceschool.portal.model.GalleryCategory;
import in.brillianceschool.portal.repository.AnnouncementRepository;
import in.brillianceschool.portal.repository.GalleryImageRepository;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import java.util.Arrays;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicSiteController {

    private final AnnouncementRepository announcements;
    private final GalleryImageRepository gallery;
    private final SchoolEventRepository schoolEvents;

    public PublicSiteController(
            AnnouncementRepository announcements,
            GalleryImageRepository gallery,
            SchoolEventRepository schoolEvents) {
        this.announcements = announcements;
        this.gallery = gallery;
        this.schoolEvents = schoolEvents;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("page", "home");
        model.addAttribute("latestAnnouncements", announcements.findAllByOrderByPublishedDateDesc().stream().limit(4).toList());
        model.addAttribute("upcomingEvents", schoolEvents.findAllByOrderByEventDateAsc().stream().limit(4).toList());
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("page", "about");
        return "about";
    }

    @GetMapping("/academics")
    public String academics(Model model) {
        model.addAttribute("page", "academics");
        model.addAttribute("upcomingEvents", schoolEvents.findAllByOrderByEventDateAsc().stream().limit(6).toList());
        return "academics";
    }

    @GetMapping("/notices")
    public String notices(@RequestParam(value = "category", required = false) AnnouncementCategory category, Model model) {
        model.addAttribute("page", "notices");
        var allNotices = announcements.findAllByOrderByPublishedDateDesc();
        var filteredNotices = category == null
                ? allNotices
                : allNotices.stream().filter(item -> item.getCategory() == category).toList();
        model.addAttribute("notices", filteredNotices);
        model.addAttribute("announcements", filteredNotices);
        model.addAttribute("categories", Arrays.asList(AnnouncementCategory.values()));
        model.addAttribute("selectedCategory", category);
        return "notices";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "portal", required = false) String portal, Model model) {
        model.addAttribute("page", "login");
        model.addAttribute("portal", "student".equalsIgnoreCase(portal) ? "Student / Parent" : "Staff / Principal");
        return "login";
    }

    @GetMapping("/gallery")
    public String gallery(@RequestParam(value = "category", required = false) GalleryCategory category, Model model) {
        model.addAttribute("page", "gallery");
        var items = category == null
                ? gallery.findAllByPublishedTrueOrderByIdDesc()
                : gallery.findAllByPublishedTrueAndCategoryOrderByIdDesc(category);
        model.addAttribute("galleryItems", items);
        model.addAttribute("galleryImages", items);
        model.addAttribute("categories", Arrays.asList(GalleryCategory.values()));
        model.addAttribute("selectedCategory", category);
        return "gallery";
    }

    @GetMapping("/admissions")
    public String admissions(Model model) {
        model.addAttribute("page", "admissions");
        if (!model.containsAttribute("admissionEnquiry")) {
            model.addAttribute("admissionEnquiry", new in.brillianceschool.portal.model.AdmissionEnquiry());
        }
        if (!model.containsAttribute("admissionTrackingForm")) {
            model.addAttribute("admissionTrackingForm",
                    new in.brillianceschool.portal.web.AdmissionTrackingForm());
        }
        return "admissions";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("page", "contact");
        if (!model.containsAttribute("contactMessage")) {
            model.addAttribute("contactMessage", new in.brillianceschool.portal.model.ContactMessage());
        }
        return "contact";
    }
}