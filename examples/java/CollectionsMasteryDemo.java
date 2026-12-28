import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runnable demonstrations for common Java Collections interview topics.
 *
 * Run:
 *   javac examples/java/CollectionsMasteryDemo.java
 *   java -cp examples/java CollectionsMasteryDemo
 */
public class CollectionsMasteryDemo {

    static final class Restaurant {
        final int id;
        final String name;
        final double rating;

        Restaurant(int id, String name, double rating) {
            this.id = id;
            this.name = name;
            this.rating = rating;
        }

        @Override
        public String toString() {
            return id + " | " + name + " | " + rating;
        }
    }

    static final class RecentRestaurants
            extends LinkedHashMap<Integer, String> {
        private static final int MAX_SIZE = 5;

        RecentRestaurants() {
            // true enables access-order mode.
            super(16, 0.75f, true);
        }

        @Override
        protected boolean removeEldestEntry(
                Map.Entry<Integer, String> eldest) {
            return size() > MAX_SIZE;
        }
    }

    public static void main(String[] args) {
        demonstrateHashMapAndComparator();
        demonstrateLinkedHashMapLru();
        demonstrateTreeMapAndTreeSet();
        demonstrateArrayListAndLinkedList();
        demonstrateSafeIteratorRemoval();
        demonstrateSynchronizedMapIteration();
        demonstrateConcurrentHashMapAtomicUpdate();
    }

    private static void demonstrateHashMapAndComparator() {
        System.out.println("\n1. HashMap update and Comparator sorting");

        Map<Integer, Restaurant> restaurants = new HashMap<>();
        restaurants.put(101, new Restaurant(101, "Dominos", 4.5));
        restaurants.put(102, new Restaurant(102, "Pizza Hut", 4.8));
        restaurants.put(103, new Restaurant(103, "Burger King", 4.5));
        restaurants.put(104, new Restaurant(104, "KFC", 4.8));

        // Same key: existing mapping is replaced, map size stays 4.
        restaurants.put(101, new Restaurant(101, "Dominos", 4.9));

        Comparator<Restaurant> byRatingThenName =
                Comparator.comparingDouble((Restaurant r) -> r.rating)
                        .reversed()
                        .thenComparing(r -> r.name);

        List<Restaurant> sorted =
                new ArrayList<>(restaurants.values());
        sorted.sort(byRatingThenName);

        System.out.println("Map size after duplicate key update: "
                + restaurants.size());
        for (Restaurant restaurant : sorted) {
            System.out.println(restaurant);
        }
        System.out.println("Lookup ID 102: " + restaurants.get(102));
    }

    private static void demonstrateLinkedHashMapLru() {
        System.out.println("\n2. Access-order LinkedHashMap with max size 5");

        RecentRestaurants recent = new RecentRestaurants();
        recent.put(101, "Dominos");
        recent.put(102, "Pizza Hut");
        recent.put(103, "KFC");
        recent.put(104, "Subway");
        recent.put(105, "Burger King");

        // Accessing 101 moves it to the most-recently-accessed end.
        recent.get(101);

        // Inserting a sixth entry evicts the eldest (least recently accessed).
        recent.put(106, "McDonalds");

        System.out.println(recent);
    }

    private static void demonstrateTreeMapAndTreeSet() {
        System.out.println("\n3. TreeMap and TreeSet ordering");

        Map<Integer, String> sortedById = new TreeMap<>();
        sortedById.put(103, "Burger King");
        sortedById.put(101, "Dominos");
        sortedById.put(102, "Pizza Hut");

        System.out.println("TreeMap: " + sortedById);
        System.out.println("Smallest ID: " + ((TreeMap<Integer, String>) sortedById).firstKey());
        System.out.println("Largest ID: " + ((TreeMap<Integer, String>) sortedById).lastKey());

        // TreeSet treats compareTo() == 0 as an existing element.
        Comparator<Restaurant> byId = Comparator.comparingInt(r -> r.id);
        Set<Restaurant> uniqueById = new TreeSet<>(byId);
        boolean firstAdded =
                uniqueById.add(new Restaurant(201, "Dominos", 4.5));
        boolean secondAdded =
                uniqueById.add(new Restaurant(201, "Pizza Hut", 4.8));

        System.out.println("First restaurant added: " + firstAdded);
        System.out.println("Same ID added again: " + secondAdded);
        System.out.println("TreeSet size: " + uniqueById.size());
    }

    private static void demonstrateArrayListAndLinkedList() {
        System.out.println("\n4. ArrayList and LinkedList");

        List<String> arrayList = new ArrayList<>();
        arrayList.add("Cart");
        arrayList.add("Payment");
        arrayList.add(1, "Address");
        arrayList.remove("Cart");
        System.out.println("ArrayList: " + arrayList);

        LinkedList<String> linkedList = new LinkedList<>();
        linkedList.add("Payment");
        linkedList.addFirst("Cart");
        linkedList.addLast("Order");
        linkedList.removeFirst();
        System.out.println("LinkedList: " + linkedList);
    }

    private static void demonstrateSafeIteratorRemoval() {
        System.out.println("\n5. Safe removal while iterating");

        Map<Integer, String> restaurants = new HashMap<>();
        restaurants.put(101, "Dominos");
        restaurants.put(102, "Pizza Hut");
        restaurants.put(103, "Burger King");

        Iterator<Integer> iterator = restaurants.keySet().iterator();
        while (iterator.hasNext()) {
            Integer id = iterator.next();
            if (id == 102) {
                iterator.remove();
            }
        }

        System.out.println("After iterator removal: " + restaurants);
    }

    private static void demonstrateSynchronizedMapIteration() {
        System.out.println("\n6. SynchronizedMap iteration");

        Map<Integer, String> synchronizedMap =
                Collections.synchronizedMap(new HashMap<>());
        synchronizedMap.put(101, "Dominos");
        synchronizedMap.put(102, "Pizza Hut");

        // The returned map's monitor must be held for the whole iteration.
        synchronized (synchronizedMap) {
            for (Map.Entry<Integer, String> entry
                    : synchronizedMap.entrySet()) {
                System.out.println(entry);
            }
        }
    }

    private static void demonstrateConcurrentHashMapAtomicUpdate() {
        System.out.println("\n7. ConcurrentHashMap atomic per-key update");

        ConcurrentHashMap<Integer, Integer> orderCounts =
                new ConcurrentHashMap<>();
        orderCounts.put(101, 10);

        // merge performs the read-modify-write atomically for this key.
        orderCounts.merge(101, 1, Integer::sum);
        orderCounts.merge(101, 1, Integer::sum);

        System.out.println("Order count after two increments: "
                + orderCounts.get(101));
    }
}
