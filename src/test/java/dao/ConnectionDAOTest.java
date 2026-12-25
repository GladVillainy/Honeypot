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
class ConnectionDAOTest {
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
    void readConnection() {
        //Make 5 connections
        Connection connection1 = Connection.builder().ip("ip1").loginName("admin").password("admin").timeStamp(LocalDateTime.now()).build();
        Connection connection2 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();
        Connection connection3 = Connection.builder().ip("ip1").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();
        Connection connection4 = Connection.builder().ip("ip2").loginName("admin").password("password").timeStamp(LocalDateTime.now()).build();
        Connection connection5 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection1);
        connectionDAO.create(connection2);
        connectionDAO.create(connection3);
        connectionDAO.create(connection4);
        connectionDAO.create(connection5);

        //Sort by ip
        Map<String, Long> ips = connectionDAO.readConnection("ip");
        assertThat(ips.size(), is(2));
        assertThat(ips.get("ip2"), is(3L));
        assertThat(ips.get("ip1"), is(2L));
        //Testing the order, most used first
        assertThat(ips.keySet(), contains("ip2", "ip1"));

        //Sort by login name
        Map<String, Long> loginNames = connectionDAO.readConnection("loginName");
        assertThat(loginNames.size(), is(2));
        assertThat(loginNames.get("root"), is(3L));
        assertThat(loginNames.get("admin"), is(2L));
        //Testing the order, most used first
        assertThat(loginNames.keySet(), contains("root", "admin"));

        //Sort by password
        Map<String, Long> passwords = connectionDAO.readConnection("password");
        assertThat(passwords.size(), is(3));
        assertThat(passwords.get("1234"), is(3L));
        assertThat(passwords.get("admin"), is(1L));
        assertThat(passwords.get("password"), is(1L));
        //Testing that the most used is first
        assertThat(passwords.keySet().iterator().next(), is("1234"));
    }

    @Test
    void readLoginCombinations() {
        //Make 5 connections
        Connection connection1 = Connection.builder().ip("ip1").loginName("admin").password("admin").timeStamp(LocalDateTime.now()).build();
        Connection connection2 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();
        Connection connection3 = Connection.builder().ip("ip1").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();
        Connection connection4 = Connection.builder().ip("ip2").loginName("admin").password("password").timeStamp(LocalDateTime.now()).build();
        Connection connection5 = Connection.builder().ip("ip2").loginName("root").password("1234").timeStamp(LocalDateTime.now()).build();

        connectionDAO.create(connection1);
        connectionDAO.create(connection2);
        connectionDAO.create(connection3);
        connectionDAO.create(connection4);
        connectionDAO.create(connection5);

        //Get combinations
        Map<String, Long> combinations = connectionDAO.readLoginCombinations();
        //Testing that the combinations are right
        assertThat(combinations.size(), is(3));
        assertThat(combinations.get("root / 1234"), is(3L));
        assertThat(combinations.get("admin / admin"), is(1L));
        assertThat(combinations.get("admin / password"), is(1L));
        //Testing that it can fail
        assertThat(combinations.get("root / admin"), nullValue());

        //Testing that the most used is first
        assertThat(combinations.keySet().iterator().next(), is("root / 1234"));
    }
}
