package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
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
@DisplayName("Infractor Service Impl. - Tests")
public class InfractorServiceTest {
    @Mock
    private MultaRepository multaRepository;

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    private Infractor infractor;
    private Vehiculo vehiculo;

    @BeforeEach
    void setUp(){
        infractor = new Infractor();
        infractor.setId(1L);
        infractor.setDni("55667788");
        infractor.setNombre("Pedro");
        infractor.setApellido("Mendoza");
        infractor.setEmail("pedro.mendoza@mail.com");
        infractor.setVehiculos(new ArrayList<>());

        vehiculo = new Vehiculo();
        vehiculo.setId(1L);
    }

    @Test
    @DisplayName("should sum all multas and add 15% of charge for the VENCIDAS")
    void shouldSumAllMultas_and_addFifteenChargeForVencidas(){
        long id = 1L;
        Multa multaPendiente = new Multa();
        multaPendiente.setMonto(200.0);
        multaPendiente.setEstado(EstadoMulta.PENDIENTE);

        Multa multaVencida = new Multa();
        multaVencida.setMonto(300.0);
        multaVencida.setEstado(EstadoMulta.VENCIDA);

        when(multaRepository.findByInfractor_IdAndEstado(id, EstadoMulta.VENCIDA))
                .thenReturn(List.of(multaVencida));
        when(multaRepository.findByInfractor_IdAndEstado(id, EstadoMulta.PENDIENTE))
                .thenReturn(List.of(multaPendiente));

        double total = infractorService.calcularDeuda(id);
        double DELTA = 0.01;
        assertEquals(545.00, total, DELTA);
        verify(multaRepository, times(2)).findByInfractor_IdAndEstado(any(), any());
    }

    @Test
    @DisplayName("Should unassign vehicle when doesn't have unpaid multas")
    void shouldUnassignVehicle_whenDoesNotHaveMultas(){
        long infractorId = 1L;
        long vehiculoId = 1L;
        infractor.getVehiculos().add(vehiculo);

        when(multaRepository.findByInfractor_IdAndEstado(infractorId, EstadoMulta.PENDIENTE)).thenReturn(List.of());
        when(multaRepository.findByInfractor_IdAndEstado(infractorId, EstadoMulta.VENCIDA)).thenReturn(List.of());
        when(infractorRepository.findById(infractorId)).thenReturn(Optional.of(infractor));
        when(vehiculoRepository.findById(vehiculoId)).thenReturn(Optional.of(vehiculo));
        infractorService.desasignarVehiculo(infractorId, vehiculoId);
        assertEquals(0, infractor.getVehiculos().size());

        verify(infractorRepository, times(1)).save(any());
    }
}
