
package com.proyecto.saludBucal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.saludBucal.entity.Rol;
import com.proyecto.saludBucal.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

	boolean existsByOdontologo_Id(Integer odontologoId);

	long countByRolAndActivoTrue(Rol rol);
	
	boolean existsByPaciente_Id(Integer pacienteId);
	Optional<Usuario> findByPaciente_Id(Integer pacienteId);
}
