package capstone.dhop.site.util;

import org.hibernate.Hibernate;
import org.hibernate.proxy.HibernateProxy;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class để xử lý lazy collections và proxies của Hibernate một cách an toàn.
 * Tránh LazyInitializationException khi truy cập collections sau khi session đã đóng.
 */
public class HibernateUtils {
    
    /**
     * Lấy collection một cách an toàn, tránh LazyInitializationException.
     * Nếu collection chưa được initialize hoặc session đã đóng, trả về empty collection.
     * 
     * @param collection Collection cần lấy (có thể là lazy collection)
     * @param <T> Type của elements trong collection
     * @return Collection đã được initialize hoặc empty collection nếu có lỗi
     */
    public static <T> Collection<T> safeGetCollection(Collection<T> collection) {
        if (collection == null) {
            return Collections.emptyList();
        }
        
        try {
            // Kiểm tra xem collection đã được initialize chưa
            if (Hibernate.isInitialized(collection)) {
                return collection;
            }
            
            // Nếu chưa initialize, thử initialize
            Hibernate.initialize(collection);
            return collection;
        } catch (Exception e) {
            // Nếu có lỗi (session đã đóng), trả về empty collection
            return Collections.emptyList();
        }
    }
    
    /**
     * Lấy Set một cách an toàn, tránh LazyInitializationException.
     * 
     * @param set Set cần lấy (có thể là lazy collection)
     * @param <T> Type của elements trong set
     * @return Set đã được initialize hoặc empty set nếu có lỗi
     */
    public static <T> Set<T> safeGetSet(Set<T> set) {
        if (set == null) {
            return new HashSet<>();
        }
        
        try {
            if (Hibernate.isInitialized(set)) {
                return set;
            }
            
            Hibernate.initialize(set);
            return set;
        } catch (Exception e) {
            return new HashSet<>();
        }
    }
    
    /**
     * Unproxy Hibernate proxy object.
     * 
     * @param entity Entity có thể là proxy
     * @param <T> Type của entity
     * @return Entity đã được unproxy
     */
    @SuppressWarnings("unchecked")
    public static <T> T unproxy(T entity) {
        if (entity == null) {
            return null;
        }
        
        if (entity instanceof HibernateProxy) {
            return (T) ((HibernateProxy) entity).getHibernateLazyInitializer().getImplementation();
        }
        
        return entity;
    }
    
    /**
     * Kiểm tra xem object có phải là Hibernate proxy chưa được initialize không.
     * 
     * @param entity Entity cần kiểm tra
     * @return true nếu là proxy chưa initialize
     */
    public static boolean isUninitializedProxy(Object entity) {
        if (entity == null) {
            return false;
        }
        
        if (entity instanceof HibernateProxy) {
            HibernateProxy proxy = (HibernateProxy) entity;
            return !proxy.getHibernateLazyInitializer().isUninitialized();
        }
        
        return false;
    }
}

