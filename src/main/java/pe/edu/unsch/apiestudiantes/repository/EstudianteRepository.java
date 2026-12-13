package pe.edu.unsch.apiestudiantes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.apiestudiantes.model.Estudiante;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
}
