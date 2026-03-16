package br.com.sjc.eventos.repository;

import br.com.sjc.eventos.model.Event;

import java.util.List;

public interface EventRepository {
    List<Event> findAll();
    void saveAll(List<Event> events);
    void initializeSeedDataIfNecessary();
}