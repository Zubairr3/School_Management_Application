package in.brillianceschool.portal.controller;

import in.brillianceschool.portal.model.SchoolEvent;
import in.brillianceschool.portal.model.SchoolEventType;
import in.brillianceschool.portal.repository.SchoolEventRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CalendarController {

    private final SchoolEventRepository eventRepository;

    public CalendarController(SchoolEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping({"/calendar", "/events", "/portal/student/calendar"})
    public String viewCalendar(
            @RequestParam(value = "type", required = false) SchoolEventType type,
            Model model) {
        model.addAttribute("page", "calendar");
        List<SchoolEvent> events = (type == null)
                ? eventRepository.findAllByOrderByEventDateAsc()
                : eventRepository.findAllByEventTypeOrderByEventDateAsc(type);

        model.addAttribute("events", events);
        model.addAttribute("schoolEvents", events);
        model.addAttribute("eventTypes", Arrays.asList(SchoolEventType.values()));
        model.addAttribute("selectedType", type);
        return "calendar";
    }
}