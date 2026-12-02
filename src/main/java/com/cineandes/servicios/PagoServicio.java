
package com.cineandes.servicios;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.EstadoCompra;
import com.cineandes.dominio.pagos.PasarelaPago;
import com.cineandes.dominio.repositorios.CompraRepositorio;

import org.springframework.stereotype.Service;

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
    public Compra pagar(Long compraId) {

        Compra compra = compraRepositorio.buscarPorId(compraId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La compra no existe")
                );

        // Solo se pueden pagar compras confirmadas.
        if (compra.getEstado() != EstadoCompra.CONFIRMADA) {
            throw new IllegalArgumentException(
                    "Solo se pueden pagar compras confirmadas"
            );
        }

        // Solicitar el pago a la pasarela.
        boolean pagoAprobado = pasarelaPago.procesarPago(
                compra.getId(),
                compra.getTotal()
        );

        if (!pagoAprobado) {
            throw new IllegalArgumentException(
                    "La pasarela rechazó el pago"
            );
        }

        // Actualizar el estado de la compra.
        compra.setEstado(EstadoCompra.PAGADA);

        compraRepositorio.guardar(compra);

        return compra;
    }
}
