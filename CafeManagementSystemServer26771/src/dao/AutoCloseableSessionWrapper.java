package dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 * AutoCloseable wrapper for Hibernate Session to ensure proper closing
 * in try-with-resources blocks
 * 
 * @author JONATHAN
 */
public class AutoCloseableSessionWrapper implements AutoCloseable {
    
    private final Session session;
    
    /**
     * Private constructor to create new wrapper
     * @param session Hibernate session
     */
    private AutoCloseableSessionWrapper(Session session) {
        this.session = session;
    }
    
    /**
     * Factory method to open a new session
     * @return Wrapped session
     */
    public static AutoCloseableSessionWrapper openSession() {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
        Session session = sessionFactory.openSession();
        return new AutoCloseableSessionWrapper(session);
    }
    
    /**
     * Get the wrapped session
     * @return Hibernate session
     */
    public Session getSession() {
        return session;
    }
    
    /**
     * Close the session when the try-with-resources block ends
     */
    @Override
    public void close() {
        if (session != null && session.isOpen()) {
            session.close();
        }
    }
}