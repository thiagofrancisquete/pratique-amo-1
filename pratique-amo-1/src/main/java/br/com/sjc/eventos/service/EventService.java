package br.com.sjc.eventos.service;

import br.com.sjc.eventos.model.Event;
import br.com.sjc.eventos.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EventService {
    private final EventRepository repository;
    private final List<Event> events;

    public EventService(EventRepository repository) {
        this.repository = repository;
        this.repository.initializeSeedDataIfNecessary();
        this.events = new ArrayList<>(repository.findAll());
    }

    public void create(Event event) {
        events.add(event);
        save();
    }

    public List<Event> listAllOrdered() {
        return events.stream()
                .sorted(Comparator.comparing(Event::getStartDateTime).thenComparing(Event::getName))
                .toList();
    }

    public List<Event> listOpenEvents() {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(event -> !event.hasOccurred(now))
                .sorted(Comparator.comparing(Event::getStartDateTime).thenComparing(Event::getName))
                .toList();
    }

    public List<Event> listPastEvents() {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(event -> event.hasOccurred(now))
                .sorted(Comparator.comparing(Event::getStartDateTime).reversed().thenComparing(Event::getName))
                .toList();
    }

    public List<Event> listHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(event -> event.isHappeningNow(now))
                .sorted(Comparator.comparing(Event::getEndDateTime).thenComparing(Event::getName))
                .toList();
    }

    public List<Event> listConfirmedEvents(String email) {
        return events.stream()
                .filter(event -> event.isParticipant(email))
                .sorted(Comparator.comparing(Event::getStartDateTime).thenComparing(Event::getName))
                .toList();
    }

    public Optional<Event> findById(UUID id) {
        return events.stream().filter(event -> event.getId().equals(id)).findFirst();
    }

    public String confirmParticipation(UUID eventId, String email) {
        Event event = findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Evento nao encontrado."));

        if (event.hasOccurred(LocalDateTime.now())) {
            return "Nao e possivel confirmar presenca em um evento que ja ocorreu.";
        }

        if (event.isParticipant(email)) {
            return "Voce ja confirmou presenca nesse evento.";
        }

        event.addParticipant(email);
        save();
        return "Presenca confirmada com sucesso.";
    }

    public String cancelParticipation(UUID eventId, String email) {
        Event event = findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Evento nao encontrado."));

        if (event.hasOccurred(LocalDateTime.now())) {
            return "Nao e possivel cancelar um evento que ja ocorreu.";
        }

        boolean removed = event.removeParticipant(email);
        if (!removed) {
            return "Voce nao possui participacao confirmada nesse evento.";
        }

        save();
        return "Participacao cancelada com sucesso.";
    }

    private void save() {
        repository.saveAll(events);
    }
}