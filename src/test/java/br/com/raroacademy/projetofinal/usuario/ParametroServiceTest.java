package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.parametro.ParametroRepositorio;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParametroServiceTest {

    @Mock
    private ParametroRepositorio parametroRepositorio;

    @Mock
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @InjectMocks
    private ParametroService parametroService;
}
