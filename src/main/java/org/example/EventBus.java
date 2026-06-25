package org.example;

/*
* Design an in-process event bus.
* Components publish events;
* other components subscribe to event types and get notified.
* Start simple — let's see a working version, then we'll make it interesting.
* */

/*
* publish and subscribe methods
* Subscriber type
* A list of subscribers - Map to store the list of subscribers
* A bus that communicates with these two
* */

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventBus {
   // Lets define the bus internal - A map that holds the event type and list of its subscribers
   //private final HashMap<Class<?>, List<Subscriber<?>>> bus = new HashMap<>();
   private final Map<Class<?>, List<Subscriber<?>>> bus = new ConcurrentHashMap<>();

   private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();

   //Lets define the process to put the subscriber into the bus
   public <T> void subscribe(Class<T> event, Subscriber<T> subscriber) {
//      if(!bus.containsKey(event.getClass())) {
//         List<Subscriber<?>> subscribers = new ArrayList<>();
//         subscribers.add(subscriber);
//         bus.put(event, subscribers);
//      } else {
//         bus.get(event).add(subscriber);
//      }

      bus.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(subscriber);
   }

   @SuppressWarnings("unchecked")
   public <T> void publish(T event) {
      List<Subscriber<?>> subscribers = bus.getOrDefault(event.getClass(), List.of());

      //Deferred: use a semaphore to bound the concurrency burst from using virtual threads
      for(Subscriber<?> s : subscribers) {
         Subscriber<T> sub = (Subscriber<T>) s;
         executorService.submit(() -> sub.onEvent(event));
      }
   }
}
