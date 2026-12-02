
package com.cineandes.servicios;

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

        // Buscar el cliente en la base de datos.
        Usuario cliente = usuarioRepositorio.buscarPorId(clienteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El cliente no existe")
                );

        // Buscar la función en la base de datos.
        Funcion funcion = funcionRepositorio.buscarPorId(funcionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La función no existe")
                );

        // Seleccionar la tarifa correspondiente.
        EstrategiaTarifa tarifa = seleccionarTarifa(cliente, funcion);

        // Calcular el precio de cada entrada.
        for (Entrada entrada : entradas) {
            entrada.setPrecio(
                    tarifa.calcularPrecio(funcion.getPrecioBase())
            );
        }

        // Construir la compra utilizando el patrón Builder.
        Compra compra = new CompraBuilder()
                .cliente(cliente)
                .funcion(funcion)
                .entradas(entradas)
                .detalles(detalles)
                .estado(EstadoCompra.PENDIENTE)
                .construir();

        // Ejecutar la cadena de validaciones.
        cadenaValidacion.validar(compra);

        // Guardar la compra en PostgreSQL.
        compraRepositorio.guardar(compra);

        return compra;
    }

    // Seleccionar la estrategia de tarifa.
    private EstrategiaTarifa seleccionarTarifa(
            Usuario cliente,
            Funcion funcion
    ) {

        // El martes tiene prioridad sobre las demás tarifas.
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

    // Consultar todas las compras.
    public List<Compra> listarTodas() {
        return compraRepositorio.listarTodas();
    }

    // Consultar una compra por su identificador.
    public Optional<Compra> buscarPorId(Long id) {
        return compraRepositorio.buscarPorId(id);
    }
}
