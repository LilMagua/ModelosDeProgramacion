package com.cineandes.servicios;

import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.CompraBuilder;
import com.cineandes.dominio.compras.DetalleCompra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.compras.EstadoCompra;
import com.cineandes.dominio.compras.TipoCliente;
import com.cineandes.dominio.compras.estrategias.EstrategiaTarifa;
import com.cineandes.dominio.compras.estrategias.TarifaDiaCine;
import com.cineandes.dominio.compras.estrategias.TarifaEstudiante;
import com.cineandes.dominio.compras.estrategias.TarifaGeneral;
import com.cineandes.dominio.compras.estrategias.TarifaSocio;
import com.cineandes.dominio.compras.validaciones.CadenaValidacionCompra;
import com.cineandes.dominio.compras.validaciones.DisponibilidadAsientos;
import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.repositorios.CompraRepositorio;
import com.cineandes.dominio.repositorios.FuncionRepositorio;
import com.cineandes.dominio.repositorios.UsuarioRepositorio;
import com.cineandes.dominio.usuarios.Usuario;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Service
public class CompraServicio {

    private final CompraRepositorio compraRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final FuncionRepositorio funcionRepositorio;
    private final CadenaValidacionCompra cadenaValidacion;

    public CompraServicio(
            CompraRepositorio compraRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            FuncionRepositorio funcionRepositorio,
            DisponibilidadAsientos disponibilidadAsientos
    ) {
        this.compraRepositorio = compraRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.funcionRepositorio = funcionRepositorio;

        this.cadenaValidacion =
                new CadenaValidacionCompra(disponibilidadAsientos);
    }

    // Registrar una nueva compra.
    public Compra crear(
            Long clienteId,
            Long funcionId,
            List<Entrada> entradas,
            List<DetalleCompra> detalles
    ) {

        Usuario cliente = usuarioRepositorio.buscarPorId(clienteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El cliente no existe")
                );

        Funcion funcion = funcionRepositorio.buscarPorId(funcionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La función no existe")
                );

        EstrategiaTarifa tarifa = seleccionarTarifa(cliente, funcion);

        // Obtener el recargo fijo correspondiente al tipo de sala.
        BigDecimal recargoFijo =
                funcion.getSala().getTipoSala().getRecargoFijo();

        // Sumar el recargo fijo al precio base de la función.
        BigDecimal precioConRecargoSala =
                funcion.getPrecioBase().add(recargoFijo);

        // Aplicar el descuento correspondiente a cada entrada.
        for (Entrada entrada : entradas) {

            entrada.setPrecio(
                    tarifa.calcularPrecio(precioConRecargoSala)
                            .setScale(2, RoundingMode.HALF_UP)
            );
        }

        Compra compra = new CompraBuilder()
                .cliente(cliente)
                .funcion(funcion)
                .entradas(entradas)
                .detalles(detalles)
                .estado(EstadoCompra.PENDIENTE)
                .construir();

        cadenaValidacion.validar(compra);

        compraRepositorio.guardar(compra);

        return compra;
    }

    // Seleccionar la estrategia de tarifa.
    private EstrategiaTarifa seleccionarTarifa(
            Usuario cliente,
            Funcion funcion
    ) {

        if (funcion.getFechaHora().getDayOfWeek() == DayOfWeek.TUESDAY) {
            return new TarifaDiaCine();
        }

        if (cliente.getTipoCliente() == TipoCliente.ESTUDIANTE) {
            return new TarifaEstudiante();
        }

        if (cliente.getTipoCliente() == TipoCliente.AFILIADO) {
            return new TarifaSocio();
        }

        return new TarifaGeneral();
    }

    // Confirmar una compra pendiente.
    public Compra confirmar(Long id) {

        Compra compra = obtenerCompra(id);

        if (compra.getEstado() != EstadoCompra.PENDIENTE) {
            throw new ConflictoException(
                    "Solo se pueden confirmar compras pendientes"
            );
        }

        compra.setEstado(EstadoCompra.CONFIRMADA);

        compraRepositorio.guardar(compra);

        return compra;
    }

    // Cancelar una compra pendiente o confirmada.
    public Compra cancelar(Long id) {

        Compra compra = obtenerCompra(id);

        if (compra.getEstado() != EstadoCompra.PENDIENTE
                && compra.getEstado() != EstadoCompra.CONFIRMADA) {

            throw new ConflictoException(
                    "No se puede cancelar una compra pagada o utilizada"
            );
        }

        compra.setEstado(EstadoCompra.CANCELADA);

        compraRepositorio.guardar(compra);

        return compra;
    }

    // Buscar una compra o informar que no existe.
    private Compra obtenerCompra(Long id) {

        return compraRepositorio.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("La compra no existe")
                );
    }

    // Consultar todas las compras.
    public List<Compra> listarTodas() {
        return compraRepositorio.listarTodas();
    }

    // Consultar una compra por su identificador.
    public Optional<Compra> buscarPorId(Long id) {
        return compraRepositorio.buscarPorId(id);
    }
}