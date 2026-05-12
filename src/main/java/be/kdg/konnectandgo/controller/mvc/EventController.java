package be.kdg.konnectandgo.controller.mvc;

import be.kdg.konnectandgo.controller.mvc.viewmodel.EventViewModel;
import be.kdg.konnectandgo.controller.mvc.viewmodel.NewEventViewModel;
import be.kdg.konnectandgo.domain.EventType;
import be.kdg.konnectandgo.domain.Location;
import be.kdg.konnectandgo.service.EventService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("events")
    public ModelAndView allEvents() {
        var mav = new ModelAndView();
        mav.setViewName("events");
        mav.addObject("allEvents", eventService.getAllEvents()
                .stream().map(event -> new EventViewModel(
                        event.getEventId(),
                        event.getEventType(),
                        event.getHostedBy(),
                        event.getDescription(),
                        event.getLocation(),
                        event.isVerified(),
                        event.getStartTime(),
                        event.getEndTime()
                )).toList());
        return mav;
    }

    @GetMapping("event")
    public ModelAndView oneEvent(@RequestParam("id") Long eventId) {
        var mav = new ModelAndView();
        mav.setViewName("event");
        mav.addObject("event", eventService.getEventById(eventId).map(event -> new EventViewModel(
                event.getEventId(),
                event.getEventType(),
                event.getHostedBy(),
                event.getDescription(),
                event.getLocation(),
                event.isVerified(),
                event.getStartTime(),
                event.getEndTime()
        )).orElseThrow());

        return mav;
    }

    @GetMapping("new-event")
    public ModelAndView newEvent() {
        var mav = new ModelAndView();
        mav.setViewName("new-event");
        mav.addObject("newEventViewModel", new NewEventViewModel(EventType.LECTURE, "", "", new Location("",0.0d,0.0d), false, null, null));
        return mav;
    }

    @PostMapping("new-event")
    public ModelAndView newEvent(@Valid @ModelAttribute NewEventViewModel newEventViewModel, BindingResult bindingResult, @AuthenticationPrincipal OidcUser oidcUser) {
        if (bindingResult.hasErrors()) {
            var mav = new ModelAndView();
            mav.setViewName("new-event");
            mav.addObject("newEventViewModel", newEventViewModel);
            return mav;
        }

        String ownerId = oidcUser != null ? oidcUser.getSubject() : null;
        var event = eventService.createEvent(newEventViewModel.eventType(),
                newEventViewModel.hostedBy(),
                newEventViewModel.description(),
                newEventViewModel.location(),
                ownerId,
                newEventViewModel.startTime(),
                newEventViewModel.endTime());
        return new ModelAndView("redirect:/event?id=" + event.getEventId());
    }
}
