package capstone.dhop.site.util;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Utility class for collection operations
 * Provides reusable methods for working with collections
 * 
 * @author DHop Development Team
 * @version 1.0
 * @since 2024
 */
public final class CollectionUtils {

    // Private constructor to prevent instantiation
    private CollectionUtils() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    /**
     * Check if collection is null or empty
     * @param collection Collection to check
     * @return true if collection is null or empty
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * Check if collection is not null and not empty
     * @param collection Collection to check
     * @return true if collection is not empty
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * Check if map is null or empty
     * @param map Map to check
     * @return true if map is null or empty
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * Check if map is not null and not empty
     * @param map Map to check
     * @return true if map is not empty
     */
    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }

    /**
     * Get first element from collection
     * @param collection Collection to get first element from
     * @param <T> Type of elements
     * @return First element or null if collection is empty
     */
    public static <T> T getFirst(Collection<T> collection) {
        if (isEmpty(collection)) return null;
        return collection.iterator().next();
    }

    /**
     * Get last element from list
     * @param list List to get last element from
     * @param <T> Type of elements
     * @return Last element or null if list is empty
     */
    public static <T> T getLast(List<T> list) {
        if (isEmpty(list)) return null;
        return list.get(list.size() - 1);
    }

    /**
     * Get element at index safely (returns null if index out of bounds)
     * @param list List to get element from
     * @param index Index of element
     * @param <T> Type of elements
     * @return Element at index or null
     */
    public static <T> T getAt(List<T> list, int index) {
        if (isEmpty(list) || index < 0 || index >= list.size()) {
            return null;
        }
        return list.get(index);
    }

    /**
     * Get size of collection safely (returns 0 for null)
     * @param collection Collection to get size of
     * @return Size of collection or 0
     */
    public static int size(Collection<?> collection) {
        return collection != null ? collection.size() : 0;
    }

    /**
     * Check if collection contains element
     * @param collection Collection to check
     * @param element Element to find
     * @param <T> Type of elements
     * @return true if collection contains element
     */
    public static <T> boolean contains(Collection<T> collection, T element) {
        return isNotEmpty(collection) && collection.contains(element);
    }

    /**
     * Filter collection by predicate
     * @param collection Collection to filter
     * @param predicate Filter predicate
     * @param <T> Type of elements
     * @return Filtered list
     */
    public static <T> List<T> filter(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return new ArrayList<>();
        return collection.stream()
            .filter(predicate)
            .collect(Collectors.toList());
    }

    /**
     * Map collection to another type
     * @param collection Collection to map
     * @param mapper Mapping function
     * @param <T> Source type
     * @param <R> Result type
     * @return Mapped list
     */
    public static <T, R> List<R> map(Collection<T> collection, Function<T, R> mapper) {
        if (isEmpty(collection)) return new ArrayList<>();
        return collection.stream()
            .map(mapper)
            .collect(Collectors.toList());
    }

    /**
     * Group collection by key
     * @param collection Collection to group
     * @param keyExtractor Key extraction function
     * @param <K> Key type
     * @param <V> Value type
     * @return Map of grouped elements
     */
    public static <K, V> Map<K, List<V>> groupBy(Collection<V> collection, Function<V, K> keyExtractor) {
        if (isEmpty(collection)) return new HashMap<>();
        return collection.stream()
            .collect(Collectors.groupingBy(keyExtractor));
    }

    /**
     * Convert collection to map
     * @param collection Collection to convert
     * @param keyExtractor Key extraction function
     * @param <K> Key type
     * @param <V> Value type
     * @return Map
     */
    public static <K, V> Map<K, V> toMap(Collection<V> collection, Function<V, K> keyExtractor) {
        if (isEmpty(collection)) return new HashMap<>();
        return collection.stream()
            .collect(Collectors.toMap(keyExtractor, Function.identity(), (v1, v2) -> v1));
    }

    /**
     * Convert collection to map with custom value mapper
     * @param collection Collection to convert
     * @param keyExtractor Key extraction function
     * @param valueExtractor Value extraction function
     * @param <T> Source type
     * @param <K> Key type
     * @param <V> Value type
     * @return Map
     */
    public static <T, K, V> Map<K, V> toMap(Collection<T> collection, 
                                             Function<T, K> keyExtractor,
                                             Function<T, V> valueExtractor) {
        if (isEmpty(collection)) return new HashMap<>();
        return collection.stream()
            .collect(Collectors.toMap(keyExtractor, valueExtractor, (v1, v2) -> v1));
    }

    /**
     * Remove duplicates from collection
     * @param collection Collection with duplicates
     * @param <T> Type of elements
     * @return List without duplicates
     */
    public static <T> List<T> removeDuplicates(Collection<T> collection) {
        if (isEmpty(collection)) return new ArrayList<>();
        return new ArrayList<>(new LinkedHashSet<>(collection));
    }

    /**
     * Partition collection into chunks of specified size
     * @param collection Collection to partition
     * @param chunkSize Size of each chunk
     * @param <T> Type of elements
     * @return List of chunks
     */
    public static <T> List<List<T>> partition(Collection<T> collection, int chunkSize) {
        if (isEmpty(collection) || chunkSize <= 0) return new ArrayList<>();
        
        List<T> list = new ArrayList<>(collection);
        List<List<T>> partitions = new ArrayList<>();
        
        for (int i = 0; i < list.size(); i += chunkSize) {
            partitions.add(list.subList(i, Math.min(i + chunkSize, list.size())));
        }
        
        return partitions;
    }

    /**
     * Find first element matching predicate
     * @param collection Collection to search
     * @param predicate Search predicate
     * @param <T> Type of elements
     * @return First matching element or null
     */
    public static <T> T findFirst(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return null;
        return collection.stream()
            .filter(predicate)
            .findFirst()
            .orElse(null);
    }

    /**
     * Check if any element matches predicate
     * @param collection Collection to check
     * @param predicate Check predicate
     * @param <T> Type of elements
     * @return true if any element matches
     */
    public static <T> boolean anyMatch(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return false;
        return collection.stream().anyMatch(predicate);
    }

    /**
     * Check if all elements match predicate
     * @param collection Collection to check
     * @param predicate Check predicate
     * @param <T> Type of elements
     * @return true if all elements match
     */
    public static <T> boolean allMatch(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return false;
        return collection.stream().allMatch(predicate);
    }

    /**
     * Check if no elements match predicate
     * @param collection Collection to check
     * @param predicate Check predicate
     * @param <T> Type of elements
     * @return true if no elements match
     */
    public static <T> boolean noneMatch(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return true;
        return collection.stream().noneMatch(predicate);
    }

    /**
     * Count elements matching predicate
     * @param collection Collection to count from
     * @param predicate Count predicate
     * @param <T> Type of elements
     * @return Number of matching elements
     */
    public static <T> long count(Collection<T> collection, Predicate<T> predicate) {
        if (isEmpty(collection)) return 0;
        return collection.stream().filter(predicate).count();
    }

    /**
     * Sort collection in natural order
     * @param collection Collection to sort
     * @param <T> Type of elements (must be Comparable)
     * @return Sorted list
     */
    public static <T extends Comparable<T>> List<T> sort(Collection<T> collection) {
        if (isEmpty(collection)) return new ArrayList<>();
        return collection.stream()
            .sorted()
            .collect(Collectors.toList());
    }

    /**
     * Sort collection using comparator
     * @param collection Collection to sort
     * @param comparator Comparator to use
     * @param <T> Type of elements
     * @return Sorted list
     */
    public static <T> List<T> sort(Collection<T> collection, Comparator<T> comparator) {
        if (isEmpty(collection)) return new ArrayList<>();
        return collection.stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    /**
     * Reverse collection
     * @param collection Collection to reverse
     * @param <T> Type of elements
     * @return Reversed list
     */
    public static <T> List<T> reverse(Collection<T> collection) {
        if (isEmpty(collection)) return new ArrayList<>();
        List<T> list = new ArrayList<>(collection);
        Collections.reverse(list);
        return list;
    }

    /**
     * Get union of two collections
     * @param collection1 First collection
     * @param collection2 Second collection
     * @param <T> Type of elements
     * @return Union of both collections (no duplicates)
     */
    public static <T> Set<T> union(Collection<T> collection1, Collection<T> collection2) {
        Set<T> result = new HashSet<>();
        if (isNotEmpty(collection1)) result.addAll(collection1);
        if (isNotEmpty(collection2)) result.addAll(collection2);
        return result;
    }

    /**
     * Get intersection of two collections
     * @param collection1 First collection
     * @param collection2 Second collection
     * @param <T> Type of elements
     * @return Intersection of both collections
     */
    public static <T> Set<T> intersection(Collection<T> collection1, Collection<T> collection2) {
        if (isEmpty(collection1) || isEmpty(collection2)) return new HashSet<>();
        
        Set<T> result = new HashSet<>(collection1);
        result.retainAll(collection2);
        return result;
    }

    /**
     * Get difference of two collections (elements in first but not in second)
     * @param collection1 First collection
     * @param collection2 Second collection
     * @param <T> Type of elements
     * @return Difference of collections
     */
    public static <T> Set<T> difference(Collection<T> collection1, Collection<T> collection2) {
        if (isEmpty(collection1)) return new HashSet<>();
        
        Set<T> result = new HashSet<>(collection1);
        if (isNotEmpty(collection2)) {
            result.removeAll(collection2);
        }
        return result;
    }

    /**
     * Flatten nested collections into single list
     * @param collections Collection of collections
     * @param <T> Type of elements
     * @return Flattened list
     */
    public static <T> List<T> flatten(Collection<? extends Collection<T>> collections) {
        if (isEmpty(collections)) return new ArrayList<>();
        return collections.stream()
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .collect(Collectors.toList());
    }

    /**
     * Take first n elements from collection
     * @param collection Collection to take from
     * @param n Number of elements to take
     * @param <T> Type of elements
     * @return List of first n elements
     */
    public static <T> List<T> take(Collection<T> collection, int n) {
        if (isEmpty(collection) || n <= 0) return new ArrayList<>();
        return collection.stream()
            .limit(n)
            .collect(Collectors.toList());
    }

    /**
     * Skip first n elements and return rest
     * @param collection Collection to skip from
     * @param n Number of elements to skip
     * @param <T> Type of elements
     * @return List of remaining elements
     */
    public static <T> List<T> skip(Collection<T> collection, int n) {
        if (isEmpty(collection) || n < 0) return new ArrayList<>(collection);
        return collection.stream()
            .skip(n)
            .collect(Collectors.toList());
    }

    /**
     * Check if collections are equal (same elements in any order)
     * @param collection1 First collection
     * @param collection2 Second collection
     * @param <T> Type of elements
     * @return true if collections contain same elements
     */
    public static <T> boolean equalContent(Collection<T> collection1, Collection<T> collection2) {
        if (collection1 == collection2) return true;
        if (collection1 == null || collection2 == null) return false;
        if (collection1.size() != collection2.size()) return false;
        
        return new HashSet<>(collection1).equals(new HashSet<>(collection2));
    }

    /**
     * Create immutable list from elements
     * @param elements Elements to include
     * @param <T> Type of elements
     * @return Immutable list
     */
    @SafeVarargs
    public static <T> List<T> immutableListOf(T... elements) {
        if (elements == null || elements.length == 0) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(Arrays.asList(elements));
    }

    /**
     * Create immutable set from elements
     * @param elements Elements to include
     * @param <T> Type of elements
     * @return Immutable set
     */
    @SafeVarargs
    public static <T> Set<T> immutableSetOf(T... elements) {
        if (elements == null || elements.length == 0) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(elements)));
    }

    /**
     * Safely add element to collection
     * @param collection Collection to add to
     * @param element Element to add
     * @param <T> Type of elements
     * @return true if element was added
     */
    public static <T> boolean safeAdd(Collection<T> collection, T element) {
        if (collection == null || element == null) return false;
        return collection.add(element);
    }

    /**
     * Safely remove element from collection
     * @param collection Collection to remove from
     * @param element Element to remove
     * @param <T> Type of elements
     * @return true if element was removed
     */
    public static <T> boolean safeRemove(Collection<T> collection, T element) {
        if (isEmpty(collection) || element == null) return false;
        return collection.remove(element);
    }

    /**
     * Convert varargs to list
     * @param elements Elements to convert
     * @param <T> Type of elements
     * @return Mutable list
     */
    @SafeVarargs
    public static <T> List<T> listOf(T... elements) {
        if (elements == null || elements.length == 0) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(elements));
    }

    /**
     * Convert varargs to set
     * @param elements Elements to convert
     * @param <T> Type of elements
     * @return Set
     */
    @SafeVarargs
    public static <T> Set<T> setOf(T... elements) {
        if (elements == null || elements.length == 0) {
            return new HashSet<>();
        }
        return new HashSet<>(Arrays.asList(elements));
    }

    /**
     * Join collection elements to string
     * @param collection Collection to join
     * @param delimiter Delimiter to use
     * @param <T> Type of elements
     * @return Joined string
     */
    public static <T> String join(Collection<T> collection, String delimiter) {
        if (isEmpty(collection)) return "";
        return collection.stream()
            .filter(Objects::nonNull)
            .map(Object::toString)
            .collect(Collectors.joining(delimiter != null ? delimiter : ""));
    }

    /**
     * Shuffle collection randomly
     * @param collection Collection to shuffle
     * @param <T> Type of elements
     * @return Shuffled list
     */
    public static <T> List<T> shuffle(Collection<T> collection) {
        if (isEmpty(collection)) return new ArrayList<>();
        List<T> list = new ArrayList<>(collection);
        Collections.shuffle(list);
        return list;
    }

    /**
     * Get random element from collection
     * @param collection Collection to get from
     * @param <T> Type of elements
     * @return Random element or null if collection is empty
     */
    public static <T> T random(Collection<T> collection) {
        if (isEmpty(collection)) return null;
        List<T> list = new ArrayList<>(collection);
        return list.get(new Random().nextInt(list.size()));
    }

    /**
     * Convert collection to array
     * @param collection Collection to convert
     * @param arraySupplier Array generator function
     * @param <T> Type of elements
     * @return Array
     */
    public static <T> T[] toArray(Collection<T> collection, Function<Integer, T[]> arraySupplier) {
        if (isEmpty(collection)) return arraySupplier.apply(0);
        return collection.toArray(arraySupplier.apply(collection.size()));
    }
}

