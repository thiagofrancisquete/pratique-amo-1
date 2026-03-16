package br.com.sjc.eventos.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Event {
    private final UUID id;
    private String name;
    private String address;
    private EventCategory category;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String description;
    private final List<String> participantEmails;

    public Event(String name,
                 String address,
                 EventCategory category,
                 LocalDateTime startDateTime,
                 LocalDateTime endDateTime,
                 String description) {
        this(UUID.randomUUID(), name, address, category, startDateTime, endDateTime, description, new ArrayList<>());
    }

    public Event(UUID id,
                 String name,
                 String address,
                 EventCategory category,
                 LocalDateTime startDateTime,
                 LocalDateTime endDateTime,
                 String description,
                 List<String> participantEmails) {
        this.id = Objects.requireNonNull(id, "id nao pode ser nulo");
        this.name = Objects.requireNonNull(name, "name nao pode ser nulo").trim();
        this.address = Objects.requireNonNull(address, "address nao pode ser nulo").trim();
        this.category = Objects.requireNonNull(category, "category nao pode ser nulo");
        this.startDateTime = Objects.requireNonNull(startDateTime, "startDateTime nao pode ser nulo");
        this.endDateTime = Objects.requireNonNull(endDateTime, "endDateTime nao pode ser nulo");
        this.description = Objects.requireNonNull(description, "description nao pode ser nulo").trim();
        this.participantEmails = new ArrayList<>(Objects.requireNonNull(participantEmails, "participantEmails nao pode ser nulo"));

        validate();
    }

    public void validate() {
        if (name.isBlank()) {
            throw new IllegalArgumentException("O nome do evento e obrigatorio.");
        }
        if (address.isBlank()) {
            throw new IllegalArgumentException("O endereco do evento e obrigatorio.");
        }
        if (description.isBlank()) {
            throw new IllegalArgumentException("A descricao do evento e obrigatoria.");
        }
        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("A data/hora final deve ser posterior a data/hora inicial.");
        }
    }

    public boolean isHappeningNow(LocalDateTime now) {
        return (now.isEqual(startDateTime) || now.isAfter(startDateTime))
                && (now.isEqual(endDateTime) || now.isBefore(endDateTime));
    }

    public boolean hasOccurred(LocalDateTime now) {
        return now.isAfter(endDateTime);
    }

    public boolean isUpcoming(LocalDateTime now) {
        return now.isBefore(startDateTime);
    }

    public boolean isParticipant(String email) {
        return participantEmails.stream().anyMatch(saved -> saved.equalsIgnoreCase(email));
    }

    public void addParticipant(String email) {
        if (!isParticipant(email)) {
            participantEmails.add(email.trim());
        }
    }

    public boolean removeParticipant(String email) {
        return participantEmails.removeIf(saved -> saved.equalsIgnoreCase(email));
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public EventCategory getCategory() {
        return category;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getParticipantEmails() {
        return new ArrayList<>(participantEmails);
    }
}