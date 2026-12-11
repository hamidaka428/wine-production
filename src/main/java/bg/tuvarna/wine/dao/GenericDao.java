package bg.tuvarna.wine.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class GenericDao<T, ID> {

    private static final Logger LOG = LogManager.getLogger(GenericDao.class);

    private final EntityManagerFactory emf;
    private final Class<T> type;

    public GenericDao(EntityManagerFactory emf, Class<T> type) {
        this.emf = emf;
        this.type = type;
    }

    public T save(T entity) {
        return inTransaction(em -> {
            em.persist(entity);
            return entity;
        });
    }

    public Optional<T> findById(ID id) {
        return read(em -> Optional.ofNullable(em.find(type, id)));
    }

    public List<T> findAll() {
        String entityName = emf.getMetamodel().entity(type).getName();
        return read(em -> em.createQuery("SELECT e FROM " + entityName + " e", type).getResultList());
    }

    public T update(T entity) {
        return inTransaction(em -> em.merge(entity));
    }

    public void delete(ID id) {
        inTransaction(em -> {
            T entity = em.find(type, id);
            if (entity != null) {
                em.remove(entity);
            }
            return null;
        });
    }

    protected <R> R read(Function<EntityManager, R> work) {
        try (EntityManager em = emf.createEntityManager()) {
            return work.apply(em);
        }
    }

    protected <R> R inTransaction(Function<EntityManager, R> work) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            LOG.error("Грешка при работа с базата ({})", type.getSimpleName(), e);
            throw e;
        } finally {
            em.close();
        }
    }
}