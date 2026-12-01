
package com.cineandes.persistencia.postgres.adaptadores;

import com.cineandes.dominio.compras.*;
import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.repositorios.CompraRepositorio;
import com.cineandes.dominio.repositorios.FuncionRepositorio;
import com.cineandes.dominio.repositorios.UsuarioRepositorio;
import com.cineandes.dominio.usuarios.Usuario;

import com.cineandes.persistencia.postgres.entidades.*;
import com.cineandes.persistencia.postgres.repositorios.*;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class CompraRepositorioPostgres implements CompraRepositorio {

    private final CompraJpaRepository compraJpaRepository;
    private final EntradaJpaRepository entradaJpaRepository;
    private final DetalleCompraJpaRepository detalleCompraJpaRepository;
    private final UsuarioJpaRepository usuarioJpaRepository;
    private final FuncionJpaRepository funcionJpaRepository;

    private final UsuarioRepositorio usuarioRepositorio;
    private final FuncionRepositorio funcionRepositorio;

    public CompraRepositorioPostgres(
            CompraJpaRepository compraJpaRepository,
            EntradaJpaRepository entradaJpaRepository,
            DetalleCompraJpaRepository detalleCompraJpaRepository,
            UsuarioJpaRepository usuarioJpaRepository,
            FuncionJpaRepository funcionJpaRepository,
            UsuarioRepositorio usuarioRepositorio,
            FuncionRepositorio funcionRepositorio
    ) {
        this.compraJpaRepository = compraJpaRepository;
        this.entradaJpaRepository = entradaJpaRepository;
        this.detalleCompraJpaRepository = detalleCompraJpaRepository;
        this.usuarioJpaRepository = usuarioJpaRepository;
        this.funcionJpaRepository = funcionJpaRepository;
        this.usuarioRepositorio = usuarioRepositorio;
        this.funcionRepositorio = funcionRepositorio;
    }

    @Override
    public void guardar(Compra compra) {

        CompraEntity entidad = convertirAEntidad(compra);

        CompraEntity entidadGuardada = compraJpaRepository.save(entidad);

        compra.setId(entidadGuardada.getId());

        // Reemplazar las entradas anteriores de la compra.
        List<EntradaEntity> entradasAnteriores =
                entradaJpaRepository.findByCompra_Id(compra.getId());

        entradaJpaRepository.deleteAll(entradasAnteriores);

        // Guardar las entradas actuales.
        for (Entrada entrada : compra.getEntradas()) {

            EntradaEntity entradaEntity = new EntradaEntity();

            entradaEntity.setCompra(entidadGuardada);
            entradaEntity.setCodigoAsiento(entrada.getCodigoAsiento());
            entradaEntity.setPrecio(entrada.getPrecio());

            EntradaEntity entradaGuardada =
                    entradaJpaRepository.save(entradaEntity);

            entrada.setId(entradaGuardada.getId());
        }

        // Reemplazar los detalles anteriores de la compra.
        List<DetalleCompraEntity> detallesAnteriores =
                detalleCompraJpaRepository.findByCompra_Id(compra.getId());

        detalleCompraJpaRepository.deleteAll(detallesAnteriores);

        // Guardar los detalles actuales.
        for (DetalleCompra detalle : compra.getDetalles()) {

            DetalleCompraEntity detalleEntity = new DetalleCompraEntity();

            detalleEntity.setCompra(entidadGuardada);
            detalleEntity.setDescripcion(detalle.getDescripcion());
            detalleEntity.setCantidad(detalle.getCantidad());
            detalleEntity.setPrecioUnitario(detalle.getPrecioUnitario());
            detalleEntity.setSubtotal(detalle.getSubtotal());

            DetalleCompraEntity detalleGuardado =
                    detalleCompraJpaRepository.save(detalleEntity);

            detalle.setId(detalleGuardado.getId());
        }
    }

    @Override
    public List<Compra> listarTodas() {

        return compraJpaRepository.findAll()
                .stream()
                .map(this::convertirADominio)
                .toList();
    }

    @Override
    public Optional<Compra> buscarPorId(Long id) {

        return compraJpaRepository.findById(id)
                .map(this::convertirADominio);
    }

    private CompraEntity convertirAEntidad(Compra compra) {

        CompraEntity entidad = new CompraEntity();

        entidad.setId(compra.getId());
        entidad.setEstado(compra.getEstado().name());
        entidad.setTipoCliente(compra.getTipoCliente().name());
        entidad.setEdadCliente(compra.getEdadCliente());
        entidad.setFechaCreacion(compra.getFechaCreacion());
        entidad.setTotal(compra.getTotal());

        UsuarioEntity clienteEntity = usuarioJpaRepository
                .findById(compra.getCliente().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("El cliente no existe"));

        FuncionEntity funcionEntity = funcionJpaRepository
                .findById(compra.getFuncion().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("La función no existe"));

        entidad.setCliente(clienteEntity);
        entidad.setFuncion(funcionEntity);

        return entidad;
    }

    private Compra convertirADominio(CompraEntity entidad) {

        Usuario cliente = usuarioRepositorio
                .buscarPorId(entidad.getCliente().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("El cliente no existe"));

        Funcion funcion = funcionRepositorio
                .buscarPorId(entidad.getFuncion().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("La función no existe"));

        List<Entrada> entradas = entradaJpaRepository
                .findByCompra_Id(entidad.getId())
                .stream()
                .map(entrada -> new Entrada(
                        entrada.getId(),
                        entrada.getCodigoAsiento(),
                        entrada.getPrecio()
                ))
                .toList();

        List<DetalleCompra> detalles = detalleCompraJpaRepository
                .findByCompra_Id(entidad.getId())
                .stream()
                .map(detalle -> new DetalleCompra(
                        detalle.getId(),
                        detalle.getDescripcion(),
                        detalle.getCantidad(),
                        detalle.getPrecioUnitario(),
                        detalle.getSubtotal()
                ))
                .toList();

        return new Compra(
                entidad.getId(),
                cliente,
                funcion,
                entradas,
                detalles,
                EstadoCompra.valueOf(entidad.getEstado()),
                TipoCliente.valueOf(entidad.getTipoCliente()),
                entidad.getFechaCreacion(),
                entidad.getTotal(),
                entidad.getEdadCliente()
        );
    }
}
