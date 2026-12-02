
package com.cineandes.servicios;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.EstadoCompra;
import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.excepciones.PagoRechazadoException;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.dominio.pagos.PasarelaPago;
import com.cineandes.dominio.repositorios.CompraRepositorio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Servicio encargado de gestionar los pagos de las compras.
@Service
public class PagoServicio {

    private final CompraRepositorio compraRepositorio;
    private final PasarelaPago pasarelaPago;

    public PagoServicio(
            CompraRepositorio compraRepositorio,
            PasarelaPago pasarelaPago
    ) {
        this.compraRepositorio = compraRepositorio;
        this.pasarelaPago = pasarelaPago;
    }

    // Procesar el pago de una compra confirmada.
    //
    // La transacción agrupa la lectura y la actualización de la compra.
    // El cobro en la pasarela externa no se puede deshacer: si el pago
    // se aprueba y luego falla el guardado, el cobro queda hecho.
    @Transactional
    public Compra pagar(Long compraId) {

        // 404: la compra no existe.
        Compra compra = compraRepositorio.buscarPorId(compraId)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("La compra no existe")
                );

        // 409: solo se pueden pagar compras confirmadas.
        if (compra.getEstado() != EstadoCompra.CONFIRMADA) {
            throw new ConflictoException(
                    "Solo se pueden pagar compras confirmadas"
            );
        }

        // Solicitar el pago a la pasarela.
        boolean pagoAprobado = pasarelaPago.procesarPago(
                compra.getId(),
                compra.getTotal()
        );

        // 402: la pasarela rechazó el cobro.
        if (!pagoAprobado) {
            throw new PagoRechazadoException(
                    "La pasarela rechazó el pago"
            );
        }

        // Actualizar el estado de la compra.
        compra.setEstado(EstadoCompra.PAGADA);

        compraRepositorio.guardar(compra);

        return compra;
    }
}
