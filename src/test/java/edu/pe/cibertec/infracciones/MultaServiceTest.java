package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.exception.InfractorBloqueadoException;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Multa Service Impl. - Tests")
public class MultaServiceTest {
    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private MultaServiceImpl multaService;

    @Test
    @DisplayName("transfer multa when infractor is not blocked and multa is not paid")
    void transferMulta_whenInfractorIsNotBlocked_And_MultaIsNotPaid(){
        long multaId = 1L;
        long infractorBId = 1L;

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);

        Infractor infractorB = new Infractor();
        infractorB.setId(infractorBId);
        infractorB.setBloqueado(false);
        infractorB.setVehiculos(new ArrayList<>());
        infractorB.getVehiculos().add(vehiculo);

        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setVehiculo(vehiculo);

        when(infractorRepository.findById(infractorBId)).thenReturn(Optional.of(infractorB));
        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multa));
        when(vehiculoRepository.findById(vehiculo.getId())).thenReturn(Optional.of(vehiculo));

        multaService.transferirMulta(multaId, infractorBId);
        assertEquals(infractorB, multa.getInfractor());
        verify(multaRepository, times(1)).save(multa);
    }

    @Test
    void throwsError_whenTransferMulta_WithInfractorIsBlocked() {
        long multaId = 1L;
        long infractorBId = 1L;

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(10L);

        Infractor infractorB = new Infractor();
        infractorB.setId(infractorBId);
        infractorB.setBloqueado(true);
        infractorB.setVehiculos(List.of(vehiculo));

        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setVehiculo(vehiculo);

        when(infractorRepository.findById(infractorBId)).thenReturn(Optional.of(infractorB));

        assertThrows(InfractorBloqueadoException.class,
                () -> multaService.transferirMulta(multaId, infractorBId));

        verify(multaRepository, never()).save(any(Multa.class));
    }
}
