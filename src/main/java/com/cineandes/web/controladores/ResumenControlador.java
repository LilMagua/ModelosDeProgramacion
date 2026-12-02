
package com.cineandes.web.controladores;

import com.cineandes.servicios.ResumenServicio;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Controlador web para mostrar el resumen de CineAndes.
@Controller
public class ResumenControlador {

    private final ResumenServicio resumenServicio;

    public ResumenControlador(ResumenServicio resumenServicio) {
        this.resumenServicio = resumenServicio;
    }

    @GetMapping("/resumen")
    public String mostrarResumen(Model model) {

        model.addAllAttributes(
                resumenServicio.obtenerResumen()
        );

        return "resumen";
    }
}
