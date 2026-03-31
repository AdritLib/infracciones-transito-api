package edu.pe.cibertec.infracciones.service;

import edu.pe.cibertec.infracciones.dto.MultaRequestDTO;
import edu.pe.cibertec.infracciones.dto.MultaResponseDTO;
import edu.pe.cibertec.infracciones.model.EstadoMulta;

import java.util.List;

public interface IMultaService {
    MultaResponseDTO registrarMulta(MultaRequestDTO dto);
    MultaResponseDTO obtenerMultaPorId(Long id);
    List<MultaResponseDTO> obtenerMultasPorInfractor(Long infractorId);
    List<MultaResponseDTO> obtenerMultasPorVehiculo(Long vehiculoId);
    List<MultaResponseDTO> obtenerMultasPorInfractorYEstado(Long infractorId, EstadoMulta estado);
    boolean existeMultaPorCodigo(String codigo);
    void transferirMulta(Long multaId, Long infractorId);
}