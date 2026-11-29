package com.campuscare.service;

import java.util.List;
import java.util.Optional;

import com.campuscare.model.Subscriber;
import com.campuscare.repository.SubscriberRepository;

/** Thin service layer for subscriber management. */
public class SubscriberService {

    private final SubscriberRepository repository;

    public SubscriberService(SubscriberRepository repository) {
        this.repository = repository;
    }

    public List<Subscriber> findAll() {
        return repository.findAll();
    }

    public Optional<Subscriber> findById(String id) {
        return repository.findById(id);
    }

    public void save(Subscriber subscriber) {
        if (repository.findById(subscriber.getId()).isPresent()) {
            repository.update(subscriber);
        } else {
            repository.insert(subscriber);
        }
    }

    public void delete(String id) {
        repository.delete(id);
    }

    public int count() {
        return repository.count();
    }
}
