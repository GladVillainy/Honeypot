package dao;

import config.HibernateTestConfig;
import entites.Connection;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GenericDAOTest {
    private final EntityManagerFactory emf = HibernateTestConfig.getEntityManagerFactory();

    ConnectionDAO connectionDAO;

    @BeforeEach
    void beforeEach() {
        connectionDAO = new ConnectionDAO(emf);
    }

    @BeforeEach
    void setUp() {
        EntityManager em = emf.createEntityManager();

        //Clean table
        em.getTransaction().begin();
        em.createQuery("DELETE FROM Connection").executeUpdate();
        em.getTransaction().commit();
        em.close();
    }

    @Test
    void create() {
        //Testing connection 1
        Connection connection1 = Connection.builder().ip("ip1").loginName("admin").password("admin").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection1);
        assertThat(connection1.getID(), notNullValue());

        //Testing connection 2
        Connection connection2 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection2);
        assertThat(connection2.getID(), notNullValue());

        //Testing connection 3
        Connection connection3 = Connection.builder().ip("ip1").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection3);
        assertThat(connection3.getID(), notNullValue());

        //Testing connection 4
        Connection connection4 = Connection.builder().ip("ip2").loginName("admin").password("password").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection4);
        assertThat(connection4.getID(), notNullValue());

        //Testing connection 5
        Connection connection5 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection5);
        assertThat(connection5.getID(), notNullValue());

        //Testing that connection 1 is not connection 2
        assertThat(connection1.getID(), not(connection2.getID()));

        //Testing that all 5 are saved
        Map<String, Long> ips = connectionDAO.readConnection("ip");
        assertThat(ips.get("ip1"), is(2L));
        assertThat(ips.get("ip2"), is(3L));
    }
}