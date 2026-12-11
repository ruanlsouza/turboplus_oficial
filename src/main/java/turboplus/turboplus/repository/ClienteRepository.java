
package turboplus.turboplus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import turboplus.turboplus.model.Cliente;

import java.util.List;

public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

    List<Cliente> findTop5ByOrderByIdDesc();

}
