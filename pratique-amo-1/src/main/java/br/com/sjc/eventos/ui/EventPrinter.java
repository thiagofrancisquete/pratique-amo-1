package br.com.sjc.eventos.ui;

import br.com.sjc.eventos.model.Event;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public final class EventPrinter {
    private EventPrinter() {
    }

    public static void printList(List<Event> events) {
        if (events.isEmpty()) {
            System.out.println("Nenhum evento encontrado.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            System.out.println((i + 1) + ". " + event.getName());
            System.out.println("   Categoria: " + event.getCategory());
            System.out.println("   Endereco: " + event.getAddress());
            System.out.println("   Inicio: " + event.getStartDateTime().format(InputUtils.DATE_TIME_FORMATTER));
            System.out.println("   Fim: " + event.getEndDateTime().format(InputUtils.DATE_TIME_FORMATTER));
            System.out.println("   Status: " + buildStatus(event, now));
            System.out.println("   Descricao: " + event.getDescription());
            System.out.println("   Participantes confirmados: " + event.getParticipantEmails().size());
            System.out.println("------------------------------------------------------------------");
        }
    }

    private static String buildStatus(Event event, LocalDateTime now) {
        if (event.isHappeningNow(now)) {
            return "OCORRENDO AGORA";
        }
        if (event.hasOccurred(now)) {
            return "JA OCORREU";
        }

        Duration duration = Duration.between(now, event.getStartDateTime());
        long totalHours = duration.toHours();
        if (totalHours >= 24) {
            long days = Math.max(1, totalHours / 24);
            return "PROXIMO - faltam " + days + " dia(s)";
        }
        long hours = Math.max(1, totalHours);
        return "PROXIMO - faltam " + hours + " hora(s)";
    }
}