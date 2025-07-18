package br.com.raroacademy.projetofinal.repository.colaborador;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;

@Repository
public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    Page<Colaborador> findByStatusAtivoTrue(Pageable pageable);

    Page<Colaborador> findByStatusAtivoFalse(Pageable pageable);

    Optional<Colaborador> findById(Long id);
    
    Colaborador findByNome(String nome);

    Page<Colaborador> findByDataAdmissaoGreaterThanEqual(LocalDate data, Pageable pageable);
}