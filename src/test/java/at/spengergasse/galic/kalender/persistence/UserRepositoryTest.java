package at.spengergasse.galic.kalender.persistence;

import at.spengergasse.galic.kalender.domain.User;
import at.spengergasse.galic.kalender.domain.richtypes.EmailAddress;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void ensureSaveAndReReadWorks() {
        var user = User.builder()
                .name("Louis Galic")
                .email(new EmailAddress("louis@example.at"))
                .passwordHash("test-password-hash")
                .build();

        var saved = repository.saveAndFlush(user);
        var id = saved.getId();
        entityManager.clear();

        var loaded = repository.findById(id).orElseThrow();

        assertThat(id).isNotNull();
        assertThat(loaded).isNotSameAs(user);
        assertThat(loaded.getName()).isEqualTo(user.getName());
        assertThat(loaded.getEmail()).isEqualTo(user.getEmail());
        assertThat(loaded.getPasswordHash()).isEqualTo(user.getPasswordHash());
        assertThat(entityManager.getEntityManager()
                .createNativeQuery("select email_address from users where id = :id", String.class)
                .setParameter("id", id)
                .getSingleResult()).isEqualTo(user.getEmail().value());
    }
}
