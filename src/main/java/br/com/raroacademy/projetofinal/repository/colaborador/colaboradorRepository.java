package br.com.raroacademy.projetofinal.repository.colaborador;

import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface colaboradorRepository extends JpaRepository<Colaborador, Long> {
}
