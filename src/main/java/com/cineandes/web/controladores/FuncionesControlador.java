
package com.cineandes.web.controladores;

import com.cineandes.dominio.funciones.Funcion;
import com.cineandes.dominio.repositorios.PeliculaRepositorio;
import com.cineandes.dominio.repositorios.SalaRepositorio;
import com.cineandes.dominio.peliculas.Pelicula;
import com.cineandes.dominio.salas.Sala;
import com.cineandes.servicios.FuncionServicio;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;

import java.util.List;

@Controller
@RequestMapping("/funciones")
public class FuncionesControlador {

    private final FuncionServicio funcionServicio;
    private final PeliculaRepositorio peliculaRepositorio;
    private final SalaRepositorio salaRepositorio;

    public FuncionesControlador(
            FuncionServicio funcionServicio,
            PeliculaRepositorio peliculaRepositorio,
            SalaRepositorio salaRepositorio
    ) {
        this.funcionServicio = funcionServicio;
        this.peliculaRepositorio = peliculaRepositorio;
        this.salaRepositorio = salaRepositorio;
    }


    // LISTAR FUNCIONES
    @GetMapping
    public String listar(Model model) {

        List<Funcion> funciones = funcionServicio.listarTodas();

        Map<Long, String> sillasDisponibles = new java.util.HashMap<>();

        for (Funcion funcion : funciones) {

            List<String> sillas = funcionServicio.obtenerSillasDisponibles(funcion);

            sillasDisponibles.put(
                    funcion.getId(),
                    String.join(", ", sillas)
            );
        }

        model.addAttribute("funciones", funciones);
        model.addAttribute("sillasDisponibles", sillasDisponibles);

        return "funciones/listar";
    }


    // MOSTRAR FORMULARIO DE CREACIÓN
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {

        model.addAttribute("funcion", new Funcion());

        cargarPeliculasYSala(model);

        return "funciones/crear";
    }

    // GUARDAR FUNCIÓN
    @PostMapping
    public String crear(
            @ModelAttribute Funcion funcion,
            RedirectAttributes redirectAttributes
    ) {
        try {
            funcionServicio.crear(funcion);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Función creada correctamente"
            );

            return "redirect:/funciones";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/funciones/crear";
        }
    }

    // MOSTRAR FORMULARIO DE EDICIÓN
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model
    ) {

        Funcion funcion = funcionServicio.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Función no encontrada"
                ));

        model.addAttribute("funcion", funcion);

        cargarPeliculasYSala(model);

        return "funciones/editar";
    }

    // ACTUALIZAR FUNCIÓN
    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @ModelAttribute Funcion funcion,
            RedirectAttributes redirectAttributes
    ) {
        try {
            funcionServicio.actualizar(id, funcion);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Función actualizada correctamente"
            );

            return "redirect:/funciones";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/funciones";
        }
    }

    // ELIMINAR FUNCIÓN
    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            funcionServicio.eliminar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Función eliminada correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/funciones";
    }

    // CARGAR PELÍCULAS Y SALAS PARA LOS FORMULARIOS
    private void cargarPeliculasYSala(Model model) {

        List<Pelicula> peliculas = peliculaRepositorio.listarTodas();
        List<Sala> salas = salaRepositorio.listarTodas();

        model.addAttribute("peliculas", peliculas);
        model.addAttribute("salas", salas);
    }
}
