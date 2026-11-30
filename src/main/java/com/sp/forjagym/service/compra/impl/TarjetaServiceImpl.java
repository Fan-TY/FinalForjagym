package com.sp.forjagym.service.compra.impl;

import com.sp.forjagym.Repository.cliente.ClienteRepository;
import com.sp.forjagym.Repository.cliente.TarjetaRepository;
import com.sp.forjagym.entity.cliente.ClienteEntity;
import com.sp.forjagym.entity.cliente.TarjetaEntity;
import com.sp.forjagym.mapper.cliente.TarjetaMapper;
import com.sp.forjagym.model.cliente.EstadoTarjeta;
import com.sp.forjagym.model.cliente.Tarjeta;
import com.sp.forjagym.service.compra.TarjetaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TarjetaServiceImpl implements TarjetaService {

    private static final String NO_VALIDA = "Los datos ingresados no corresponden a una tarjeta válida";
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("MM/yy");

    private final TarjetaRepository tarjetaRepository;
    private final ClienteRepository clienteRepository;
    private final TarjetaMapper tarjetaMapper;

    public TarjetaServiceImpl(TarjetaRepository tarjetaRepository,
                              ClienteRepository clienteRepository,
                              TarjetaMapper tarjetaMapper) {
        this.tarjetaRepository = tarjetaRepository;
        this.clienteRepository = clienteRepository;
        this.tarjetaMapper = tarjetaMapper;
    }

    @Override
    @Transactional
    public Tarjeta agregar(Long idCliente, String numero, String vencimiento, String cvv) {
        validarFormato(numero, vencimiento, cvv);
        ClienteEntity cliente = buscarCliente(idCliente);
        if (cliente.getTarjeta() != null) {
            throw new IllegalStateException("Ya tienes una tarjeta registrada. Elimínala antes de agregar otra");
        }
        TarjetaEntity tarjeta = buscarCoincidente(numero, vencimiento, cvv);
        if (tarjeta.getClienteEntity() != null || tarjeta.getEstado() != EstadoTarjeta.inactivo) {
            throw new IllegalStateException("La tarjeta no está disponible");
        }
        asignar(tarjeta, cliente);
        return tarjetaMapper.toModel(tarjetaRepository.save(tarjeta));
    }

    @Override
    @Transactional
    public void desvincular(Long idCliente, Long idTarjeta) {
        TarjetaEntity tarjeta = tarjetaRepository.findByIdAndClienteEntity_Id(idTarjeta, idCliente)
                .orElseThrow(() -> new IllegalArgumentException("La tarjeta no pertenece al cliente"));
        tarjeta.setClienteEntity(null);
        tarjeta.setTitular(null);
        tarjeta.setEstado(EstadoTarjeta.inactivo);
        tarjetaRepository.save(tarjeta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarjeta> listarPorCliente(Long idCliente) {
        return tarjetaMapper.toModelList(
                tarjetaRepository.findByClienteEntity_IdAndEstado(idCliente, EstadoTarjeta.activo));
    }

    @Override
    @Transactional(readOnly = true)
    public Tarjeta buscarPorId(Long id) {
        return tarjetaRepository.findById(id)
                .map(tarjetaMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Tarjeta no encontrada: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Tarjeta buscarPorNumero(String numeroTarjeta) {
        return tarjetaRepository.findByNumero(normalizar(numeroTarjeta))
                .map(tarjetaMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Tarjeta no registrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Tarjeta> listar() {
        return tarjetaMapper.toModelList(tarjetaRepository.findAll());
    }

    @Override
    @Transactional
    public void vincular(Long idCliente, Long idTarjeta) {
        ClienteEntity cliente = buscarCliente(idCliente);
        TarjetaEntity tarjeta = tarjetaRepository.findById(idTarjeta)
                .orElseThrow(() -> new IllegalArgumentException("La tarjeta seleccionada no existe"));
        if (tarjeta.getClienteEntity() != null
                && !tarjeta.getClienteEntity().getId().equals(idCliente)) {
            throw new IllegalStateException("La tarjeta ya pertenece a otro cliente");
        }
        if (cliente.getTarjeta() != null && !cliente.getTarjeta().getId().equals(idTarjeta)) {
            throw new IllegalStateException("El cliente ya tiene otra tarjeta vinculada");
        }
        asignar(tarjeta, cliente);
        tarjetaRepository.save(tarjeta);
    }

    @Override
    @Transactional(readOnly = true)
    public Tarjeta validarPago(Long idCliente, String numero, String vencimiento, String cvv) {
        validarFormato(numero, vencimiento, cvv);
        TarjetaEntity tarjeta = buscarCoincidente(numero, vencimiento, cvv);
        if (tarjeta.getEstado() != EstadoTarjeta.activo
                || tarjeta.getClienteEntity() == null
                || !tarjeta.getClienteEntity().getId().equals(idCliente)) {
            throw new IllegalArgumentException(NO_VALIDA);
        }
        return tarjetaMapper.toModel(tarjeta);
    }

    private void asignar(TarjetaEntity tarjeta, ClienteEntity cliente) {
        tarjeta.setClienteEntity(cliente);
        tarjeta.setEstado(EstadoTarjeta.activo);
        tarjeta.setTitular(cliente.getNombre() + " " + cliente.getApellido());
    }

    private TarjetaEntity buscarCoincidente(String numero, String vencimiento, String cvv) {
        TarjetaEntity tarjeta = tarjetaRepository.findByNumero(normalizar(numero))
                .orElseThrow(() -> new IllegalArgumentException(NO_VALIDA));
        YearMonth vence = YearMonth.parse(vencimiento.trim(), FORMATO);
        boolean coincide = cvv.trim().equals(tarjeta.getCvv())
                && tarjeta.getFechaExpiracion() != null
                && YearMonth.from(tarjeta.getFechaExpiracion()).equals(vence);
        if (!coincide) {
            throw new IllegalArgumentException(NO_VALIDA);
        }
        if (vence.isBefore(YearMonth.now())) {
            throw new IllegalArgumentException("La tarjeta está vencida");
        }
        return tarjeta;
    }

    private void validarFormato(String numero, String vencimiento, String cvv) {
        if (!normalizar(numero).matches("\\d{13,19}")) {
            throw new IllegalArgumentException("El número de tarjeta debe tener entre 13 y 19 dígitos");
        }
        if (vencimiento == null || !vencimiento.trim().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new IllegalArgumentException("El vencimiento debe tener formato MM/AA");
        }
        if (cvv == null || !cvv.trim().matches("\\d{3,4}")) {
            throw new IllegalArgumentException("El CVV debe tener 3 o 4 dígitos");
        }
    }

    private ClienteEntity buscarCliente(Long idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
    }

    private String normalizar(String numero) {
        return numero == null ? "" : numero.replaceAll("[\\s-]", "");
    }
}