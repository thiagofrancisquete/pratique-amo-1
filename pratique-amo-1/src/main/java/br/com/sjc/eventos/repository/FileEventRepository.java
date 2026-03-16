package br.com.sjc.eventos.repository;

import br.com.sjc.eventos.model.Event;
import br.com.sjc.eventos.model.EventCategory;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class FileEventRepository implements EventRepository {
    private static final String DELIMITER = ";";
    private final Path filePath;

    public FileEventRepository(String fileName) {
        this.filePath = Path.of(fileName);
    }

    @Override
    public List<Event> findAll() {
        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }

        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<Event> events = new ArrayList<>();

            for (String line : lines) {
                if (line == null || line.isBlank()) {
                    continue;
                }
                events.add(fromLine(line));
            }
            return events;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler o arquivo de eventos.", e);
        }
    }

    @Override
    public void saveAll(List<Event> events) {
        try {
            List<String> lines = events.stream()
                    .map(this::toLine)
                    .toList();

            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao salvar o arquivo de eventos.", e);
        }
    }

    @Override
    public void initializeSeedDataIfNecessary() {
        if (Files.exists(filePath) && !findAll().isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<Event> seedEvents = List.of(
                new Event(
                        "Feira Gastronômica do Vicentina",
                        "Parque Vicentina Aranha - Sao Jose dos Campos",
                        EventCategory.GASTRONOMIA,
                        now.plusHours(2),
                        now.plusHours(6),
                        "Evento ficticio com food trucks, doces artesanais e musica ao vivo."
                ),
                new Event(
                        "Corrida de Rua no Jardim Aquarius",
                        "Praca Ulisses Guimaraes - Jardim Aquarius - Sao Jose dos Campos",
                        EventCategory.ESPORTIVO,
                        now.plusDays(1).withHour(7).withMinute(0),
                        now.plusDays(1).withHour(10).withMinute(0),
                        "Evento ficticio esportivo com caminhada e corrida."
                ),
                new Event(
                        "Show de Bandas Locais",
                        "Parque da Cidade Roberto Burle Marx - Sao Jose dos Campos",
                        EventCategory.SHOW,
                        now.plusDays(2).withHour(19).withMinute(0),
                        now.plusDays(2).withHour(22).withMinute(30),
                        "Apresentacao ficticia de bandas independentes da cidade."
                ),
                new Event(
                        "Workshop de Tecnologia no Parque Tecnologico",
                        "Parque Tecnologico de Sao Jose dos Campos",
                        EventCategory.TECNOLOGIA,
                        now.minusHours(1),
                        now.plusHours(2),
                        "Evento ficticio com palestras sobre inovacao e programacao."
                ),
                new Event(
                        "Feira Cultural no Centro",
                        "Praca Afonso Pena - Centro - Sao Jose dos Campos",
                        EventCategory.CULTURA,
                        now.minusDays(2).withHour(10).withMinute(0),
                        now.minusDays(2).withHour(16).withMinute(0),
                        "Evento ficticio com artesanato, apresentacoes artisticas e gastronomia."
                )
        );

        saveAll(seedEvents);
    }

    private String toLine(Event event) {
        String participants = String.join(",", event.getParticipantEmails());

        return String.join(DELIMITER,
                encode(event.getId().toString()),
                encode(event.getName()),
                encode(event.getAddress()),
                encode(event.getCategory().name()),
                encode(event.getStartDateTime().toString()),
                encode(event.getEndDateTime().toString()),
                encode(event.getDescription()),
                encode(participants));
    }

    private Event fromLine(String line) {
        String[] parts = line.split(DELIMITER, -1);

        if (parts.length < 8) {
            throw new IllegalStateException("Linha do arquivo de eventos invalida: " + line);
        }

        UUID id = UUID.fromString(decode(parts[0]));
        String name = decode(parts[1]);
        String address = decode(parts[2]);
        EventCategory category = EventCategory.valueOf(decode(parts[3]));
        LocalDateTime start = LocalDateTime.parse(decode(parts[4]));
        LocalDateTime end = LocalDateTime.parse(decode(parts[5]));
        String description = decode(parts[6]);
        String participantsJoined = decode(parts[7]);

        List<String> participants = participantsJoined.isBlank()
                ? new ArrayList<>()
                : Arrays.stream(participantsJoined.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(ArrayList::new));

        return new Event(id, name, address, category, start, end, description, participants);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}