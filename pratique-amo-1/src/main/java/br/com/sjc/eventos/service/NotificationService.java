package br.com.sjc.eventos.service;

import br.com.sjc.eventos.model.Event;
import br.com.sjc.eventos.model.User;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private final EventService eventService;

    public NotificationService(EventService eventService) {
        this.eventService = eventService;
    }

    public List<String> generateNotifications(User user) {
        List<String> notifications = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        List<Event> confirmedEvents = eventService.listConfirmedEvents(user.getEmail());

        for (Event event : confirmedEvents) {
            if (event.isHappeningNow(now)) {
                notifications.add("[CONFIRMADO AGORA] O evento '" + event.getName() + "' esta acontecendo neste momento.");
            } else if (event.isUpcoming(now)) {
                Duration duration = Duration.between(now, event.getStartDateTime());
                long hours = duration.toHours();
                if (hours <= 24) {
                    notifications.add("[CONFIRMADO EM BREVE] O evento '" + event.getName() + "' comeca em aproximadamente " + hours + " hora(s).");
                }
            }
        }

        List<Event> happeningNow = eventService.listHappeningNow();
        for (Event event : happeningNow) {
            notifications.add("[CIDADE] Ha um evento acontecendo agora em " + user.getCity() + ": '" + event.getName() + "'.");
        }

        if (notifications.isEmpty()) {
            notifications.add("Nenhuma notificacao no momento.");
        }

        return notifications;
    }
}