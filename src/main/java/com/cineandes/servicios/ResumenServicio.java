
package com.cineandes.servicios;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.EstadoCompra;
import com.cineandes.dominio.repositorios.CompraRepositorio;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
                .filter(compra ->
                        compra.getEstado() == EstadoCompra.PAGADA)
                .count();

        long entradasVendidas = compras.stream()
                .filter(compra ->
                        compra.getEstado() == EstadoCompra.PAGADA)
                .mapToLong(compra -> compra.getEntradas().size())
                .sum();

        BigDecimal ingresos = compras.stream()
                .filter(compra ->
                        compra.getEstado() == EstadoCompra.PAGADA)
                .map(Compra::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "totalCompras", totalCompras,
                "comprasPagadas", comprasPagadas,
                "entradasVendidas", entradasVendidas,
                "ingresos", ingresos
        );
    }
}
