package bg.tuvarna.wine.dao;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericDaoTest {

    private EntityManagerFactory emf;
    private GenericDao<TestItem, Long> dao;

    @BeforeEach
    void setUp() {
        emf = Persistence.createEntityManagerFactory("testPU");
        dao = new GenericDao<>(emf, TestItem.class);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void saveGivesIdAndFindByIdReturnsIt() {
        TestItem saved = dao.save(new TestItem("Мавруд"));

        assertNotNull(saved.getId());
        assertEquals("Мавруд", dao.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(dao.findById(999L).isEmpty());
    }

    @Test
    void findAllReturnsEverySavedItem() {
        dao.save(new TestItem("Мавруд"));
        dao.save(new TestItem("Димят"));

        assertEquals(2, dao.findAll().size());
    }

    @Test
    void updateChangesStoredValue() {
        TestItem item = dao.save(new TestItem("Мавруд"));
        item.setName("Мелник");

        dao.update(item);

        assertEquals("Мелник", dao.findById(item.getId()).orElseThrow().getName());
    }

    @Test
    void deleteRemovesItem() {
        TestItem item = dao.save(new TestItem("Мавруд"));

        dao.delete(item.getId());

        assertTrue(dao.findById(item.getId()).isEmpty());
    }
}