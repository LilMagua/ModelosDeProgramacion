
package com.cineandes.servicios;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.EstadoCompra;
import com.cineandes.dominio.repositorios.CompraRepositorio;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResumenServicio {

    private final CompraRepositorio compraRepositorio;

    public ResumenServicio(CompraRepositorio compraRepositorio) {
        this.compraRepositorio = compraRepositorio;
    }

    // Consultar el resumen general de CineAndes.
    public Map<String, Object> obtenerResumen() {

        List<Compra> compras = compraRepositorio.listarTodas();

        long totalCompras = compras.size();

        long comprasPagadas = compras.stream()
                .filter(this::estaPagada)
                .count();

        long entradasVendidas = compras.stream()
                .filter(this::estaPagada)
                .mapToLong(compra -> compra.getEntradas().size())
                .sum();

        BigDecimal ingresos = compras.stream()
                .filter(this::estaPagada)
                .map(Compra::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // LinkedHashMap mantiene el orden de las claves en el JSON.
        Map<String, Object> resumen = new LinkedHashMap<>();

        resumen.put("totalCompras", totalCompras);
        resumen.put("comprasPagadas", comprasPagadas);
        resumen.put("entradasVendidas", entradasVendidas);
        resumen.put("ingresos", ingresos);

        return resumen;
    }

    // Una compra ya se cobró si está PAGADA o UTILIZADA: para usarla
    // primero tuvo que pagarse, así que sigue sumando en las ventas.
    private boolean estaPagada(Compra compra) {

        return compra.getEstado() == EstadoCompra.PAGADA
                || compra.getEstado() == EstadoCompra.UTILIZADA;
    }
}
