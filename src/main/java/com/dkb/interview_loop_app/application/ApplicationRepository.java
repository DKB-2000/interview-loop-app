package com.dkb.interview_loop_app.application;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ApplicationRepository {
    private final Map<Long, Application> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Application save(Application application) {
        Long id = sequence.incrementAndGet();
        application.assignId(id);
        store.put(id, application);
        return application;
    }

    public Optional<Application> findById(Long id){
        return Optional.ofNullable(store.get(id));
    }

    public List<Application> findAll(){
        return new ArrayList<>(store.values());
    }

    public void deleteById(Long id){
        store.remove(id);
    }
}
