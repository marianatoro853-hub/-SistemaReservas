package co.edu.sena.reservas.catalogo.repository;

import co.edu.sena.reservas.catalogo.model.Turno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para la entidad Turno.
 */
@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    List<Turno> findAllByOrderByHoraInicioAsc();
}
