package br.com.sjc.eventos;

import br.com.sjc.eventos.repository.EventRepository;
import br.com.sjc.eventos.repository.FileEventRepository;
import br.com.sjc.eventos.service.EventService;
import br.com.sjc.eventos.service.NotificationService;
import br.com.sjc.eventos.service.UserService;
import br.com.sjc.eventos.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        EventRepository repository = new FileEventRepository("events.data");
        EventService eventService = new EventService(repository);
        UserService userService = new UserService();
        NotificationService notificationService = new NotificationService(eventService);

        ConsoleMenu consoleMenu = new ConsoleMenu(eventService, userService, notificationService);
        consoleMenu.run();
    }
}