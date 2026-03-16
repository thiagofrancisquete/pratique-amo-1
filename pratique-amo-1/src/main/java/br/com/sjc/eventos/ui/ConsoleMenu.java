package br.com.sjc.eventos.ui;

import br.com.sjc.eventos.model.Event;
import br.com.sjc.eventos.model.EventCategory;
import br.com.sjc.eventos.model.User;
import br.com.sjc.eventos.service.EventService;
import br.com.sjc.eventos.service.NotificationService;
import br.com.sjc.eventos.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final EventService eventService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final Scanner scanner;

    public ConsoleMenu(EventService eventService, UserService userService, NotificationService notificationService) {
        this.eventService = eventService;
        this.userService = userService;
        this.notificationService = notificationService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        int option;
        do {
            printHeader();
            printCurrentUser();
            printOptions();
            option = InputUtils.readInt(scanner, "Escolha uma opcao: ", 0, 9);
            System.out.println();

            switch (option) {
                case 1 -> registerUser();
                case 2 -> registerEvent();
                case 3 -> listAllEvents();
                case 4 -> confirmParticipation();
                case 5 -> listConfirmedEvents();
                case 6 -> cancelParticipation();
                case 7 -> listNotifications();
                case 8 -> listEventsHappeningNow();
                case 9 -> listPastEvents();
                case 0 -> System.out.println("Encerrando o sistema...");
                default -> System.out.println("Opcao invalida.");
            }

            if (option != 0) {
                pause();
            }
        } while (option != 0);
    }

    private void registerUser() {
        System.out.println("=== CADASTRO DE USUARIO ===");
        String name = InputUtils.readRequiredString(scanner, "Nome: ");
        String email = InputUtils.readRequiredString(scanner, "E-mail: ");
        String city = InputUtils.readStringWithDefault(scanner, "Cidade", "Sao Jose dos Campos");
        int age = InputUtils.readInt(scanner, "Idade: ", 1, 120);

        User user = userService.register(name, email, city, age);
        System.out.println("Usuario cadastrado com sucesso: " + user.getName());
    }

    private void registerEvent() {
        System.out.println("=== CADASTRO DE EVENTO ===");
        String name = InputUtils.readRequiredString(scanner, "Nome do evento: ");
        String address = InputUtils.readRequiredString(scanner, "Endereco: ");
        EventCategory category = InputUtils.readCategory(scanner);
        LocalDateTime startDateTime = InputUtils.readDateTime(scanner, "Inicio (dd/MM/yyyy HH:mm): ");
        LocalDateTime endDateTime = InputUtils.readDateTime(scanner, "Fim (dd/MM/yyyy HH:mm): ");
        String description = InputUtils.readRequiredString(scanner, "Descricao: ");

        Event event = new Event(name, address, category, startDateTime, endDateTime, description);
        eventService.create(event);
        System.out.println("Evento cadastrado com sucesso.");
    }

    private void listAllEvents() {
        System.out.println("=== TODOS OS EVENTOS ===");
        EventPrinter.printList(eventService.listAllOrdered());
    }

    private void confirmParticipation() {
        System.out.println("=== CONFIRMAR PARTICIPACAO ===");
        User user = requireUser();
        if (user == null) {
            return;
        }

        List<Event> openEvents = eventService.listOpenEvents();
        if (openEvents.isEmpty()) {
            System.out.println("Nao ha eventos disponiveis para participacao.");
            return;
        }

        EventPrinter.printList(openEvents);
        int option = InputUtils.readInt(scanner, "Digite o numero do evento: ", 1, openEvents.size());
        Event selectedEvent = openEvents.get(option - 1);

        String message = eventService.confirmParticipation(selectedEvent.getId(), user.getEmail());
        System.out.println(message);
    }

    private void listConfirmedEvents() {
        System.out.println("=== MEUS EVENTOS CONFIRMADOS ===");
        User user = requireUser();
        if (user == null) {
            return;
        }

        EventPrinter.printList(eventService.listConfirmedEvents(user.getEmail()));
    }

    private void cancelParticipation() {
        System.out.println("=== CANCELAR PARTICIPACAO ===");
        User user = requireUser();
        if (user == null) {
            return;
        }

        List<Event> confirmedEvents = eventService.listConfirmedEvents(user.getEmail()).stream()
                .filter(event -> !event.hasOccurred(LocalDateTime.now()))
                .toList();

        if (confirmedEvents.isEmpty()) {
            System.out.println("Voce nao possui participacoes futuras/ativas para cancelar.");
            return;
        }

        EventPrinter.printList(confirmedEvents);
        int option = InputUtils.readInt(scanner, "Digite o numero do evento: ", 1, confirmedEvents.size());
        Event selectedEvent = confirmedEvents.get(option - 1);

        String message = eventService.cancelParticipation(selectedEvent.getId(), user.getEmail());
        System.out.println(message);
    }

    private void listNotifications() {
        System.out.println("=== NOTIFICACOES ===");
        User user = requireUser();
        if (user == null) {
            return;
        }

        List<String> notifications = notificationService.generateNotifications(user);
        notifications.forEach(notification -> System.out.println("- " + notification));
    }

    private void listEventsHappeningNow() {
        System.out.println("=== EVENTOS ACONTECENDO AGORA ===");
        EventPrinter.printList(eventService.listHappeningNow());
    }

    private void listPastEvents() {
        System.out.println("=== EVENTOS JA OCORRIDOS ===");
        EventPrinter.printList(eventService.listPastEvents());
    }

    private User requireUser() {
        return userService.getCurrentUser().orElseGet(() -> {
            System.out.println("Cadastre um usuario antes de usar esta funcionalidade.");
            return null;
        });
    }

    private void printHeader() {
        System.out.println("====================================================");
        System.out.println(" SISTEMA DE EVENTOS - SAO JOSE DOS CAMPOS (CONSOLE) ");
        System.out.println("====================================================");
    }

    private void printCurrentUser() {
        System.out.println(userService.getCurrentUser()
                .map(user -> "Usuario atual: " + user.getName() + " | " + user.getEmail())
                .orElse("Usuario atual: nenhum usuario cadastrado nesta execucao."));
        System.out.println();
    }

    private void printOptions() {
        System.out.println("1 - Cadastrar usuario");
        System.out.println("2 - Cadastrar evento");
        System.out.println("3 - Listar todos os eventos");
        System.out.println("4 - Confirmar participacao em evento");
        System.out.println("5 - Ver meus eventos confirmados");
        System.out.println("6 - Cancelar participacao");
        System.out.println("7 - Ver notificacoes");
        System.out.println("8 - Ver eventos acontecendo agora");
        System.out.println("9 - Ver eventos que ja ocorreram");
        System.out.println("0 - Sair");
        System.out.println();
    }

    private void pause() {
        System.out.println();
        System.out.print("Pressione ENTER para continuar...");
        scanner.nextLine();
        System.out.println();
    }
}