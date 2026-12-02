
package com.cineandes.servicios;

// Clases del dominio
import com.cineandes.dominio.excepciones.ConflictoException;
import com.cineandes.dominio.excepciones.RecursoNoEncontradoException;
import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.dominio.compras.validaciones.DisponibilidadAsientos;

// Interfaces de los repositorios
import com.cineandes.dominio.repositorios.FuncionRepositorio;
import com.cineandes.dominio.repositorios.PeliculaRepositorio;
import com.cineandes.dominio.repositorios.SalaRepositorio;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

@Service
public class FuncionServicio {

    private final FuncionRepositorio funcionRepositorio;
    private final PeliculaRepositorio peliculaRepositorio;
    private final SalaRepositorio salaRepositorio;
    private final DisponibilidadAsientos disponibilidadAsientos;

    public FuncionServicio(
            FuncionRepositorio funcionRepositorio,
            PeliculaRepositorio peliculaRepositorio,
            SalaRepositorio salaRepositorio,
            DisponibilidadAsientos disponibilidadAsientos
    ) {
        this.funcionRepositorio = funcionRepositorio;
        this.peliculaRepositorio = peliculaRepositorio;
        this.salaRepositorio = salaRepositorio;
        this.disponibilidadAsientos = disponibilidadAsientos;
    }

    // Crear una nueva función
    public Funcion crear(Funcion funcion) {

        validarDatos(funcion, null);

        Pelicula pelicula = peliculaRepositorio.buscarPorId(
                funcion.getPelicula().getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("La película no existe")
        );

        Sala sala = salaRepositorio.buscarPorId(
                funcion.getSala().getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("La sala no existe")
        );

        validarCapacidadSala(sala);

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);

        funcionRepositorio.guardar(funcion);

        return funcion;
    }

    // Listar todas las funciones
    public List<Funcion> listarTodas() {
        return funcionRepositorio.listarTodas();
    }

    // Buscar una función por su identificador
    public Optional<Funcion> buscarPorId(Long id) {
        return funcionRepositorio.buscarPorId(id);
    }

    // Obtener las sillas disponibles de una función
    public List<String> obtenerSillasDisponibles(Funcion funcion) {

        if (funcion == null || funcion.getSala() == null ||
                funcion.getSala().getCapacidad() == null) {
            throw new IllegalArgumentException(
                    "La función no tiene una sala con capacidad válida"
            );
        }

        int capacidad = funcion.getSala().getCapacidad();

        if (capacidad < 1 || capacidad > 20) {
            throw new IllegalArgumentException(
                    "La capacidad de la sala debe estar entre 1 y 20 sillas"
            );
        }

        Set<String> sillasOcupadas =
                disponibilidadAsientos.obtenerAsientosOcupados(funcion);

        return IntStream.rangeClosed(1, capacidad)
                .mapToObj(numero -> "A" + numero)
                .filter(codigo -> !sillasOcupadas.contains(codigo))
                .toList();
    }

    // Actualizar una función existente
    public Funcion actualizar(Long id, Funcion datosActualizados) {

        Funcion funcionExistente = funcionRepositorio.buscarPorId(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("La función no existe")
                );

        validarDatos(datosActualizados, id);

        Pelicula pelicula = peliculaRepositorio.buscarPorId(
                datosActualizados.getPelicula().getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("La película no existe")
        );

        Sala sala = salaRepositorio.buscarPorId(
                datosActualizados.getSala().getId()
        ).orElseThrow(() ->
                new IllegalArgumentException("La sala no existe")
        );

        validarCapacidadSala(sala);

        funcionExistente.setPelicula(pelicula);
        funcionExistente.setSala(sala);
        funcionExistente.setFechaHora(datosActualizados.getFechaHora());
        funcionExistente.setPrecioBase(datosActualizados.getPrecioBase());
        funcionExistente.setEstado(datosActualizados.getEstado());

        funcionRepositorio.guardar(funcionExistente);

        return funcionExistente;
    }

    // Eliminar una función
    public void eliminar(Long id) {

        if (funcionRepositorio.buscarPorId(id).isEmpty()) {
            throw new RecursoNoEncontradoException("La función no existe");
        }

        funcionRepositorio.eliminar(id);
    }

    // Validar que la capacidad de la sala no supere 20 sillas
    private void validarCapacidadSala(Sala sala) {

        if (sala.getCapacidad() == null ||
                sala.getCapacidad() < 1 ||
                sala.getCapacidad() > 20) {

            throw new IllegalArgumentException(
                    "La capacidad de la sala debe estar entre 1 y 20 sillas"
            );
        }
    }

    // Validar los datos de una función
    private void validarDatos(Funcion funcion, Long idActual) {

        if (funcion == null) {
            throw new IllegalArgumentException("Los datos de la función son obligatorios");
        }

        if (funcion.getPelicula() == null || funcion.getPelicula().getId() == null) {
            throw new IllegalArgumentException("Debes seleccionar una película");
        }

        if (funcion.getSala() == null || funcion.getSala().getId() == null) {
            throw new IllegalArgumentException("Debes seleccionar una sala");
        }

        if (funcion.getFechaHora() == null) {
            throw new IllegalArgumentException("La fecha y hora son obligatorias");
        }

        if (funcion.getPrecioBase() == null ||
                funcion.getPrecioBase().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }

        if (funcion.getEstado() == null ||
                !(funcion.getEstado().equals("PROGRAMADA") ||
                  funcion.getEstado().equals("CANCELADA") ||
                  funcion.getEstado().equals("FINALIZADA"))) {

            throw new IllegalArgumentException("El estado de la función no es válido");
        }

        // Comprobar que no exista otra función en la misma sala y horario
        List<Funcion> funciones = funcionRepositorio.listarTodas();

        for (Funcion otraFuncion : funciones) {

            boolean esOtraFuncion =
                    !Objects.equals(otraFuncion.getId(), idActual);

            boolean mismaSala =
                    Objects.equals(
                            otraFuncion.getSala().getId(),
                            funcion.getSala().getId()
                    );

            boolean mismaFecha =
                    otraFuncion.getFechaHora().equals(funcion.getFechaHora());

            if (esOtraFuncion && mismaSala && mismaFecha) {
                throw new ConflictoException(
                        "Ya existe una función programada en esa sala y horario"
                );
            }
        }
    }
}
