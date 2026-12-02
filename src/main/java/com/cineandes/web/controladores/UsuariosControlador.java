
package com.cineandes.web.controladores;

import com.cineandes.dominio.compras.TipoCliente;
import com.cineandes.dominio.usuarios.Usuario;
import com.cineandes.servicios.UsuarioServicio;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuariosControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuariosControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    // LISTAR USUARIOS
    @GetMapping
    public String listar(Model model) {
        model.addAttribute(
                "usuarios",
                usuarioServicio.listarTodos()
        );

        return "usuarios/listar";
    }

    // MOSTRAR FORMULARIO DE CREACIÓN
    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("tiposCliente", TipoCliente.values());

        return "usuarios/crear";
    }

    // GUARDAR USUARIO
    @PostMapping
    public String crear(
            @ModelAttribute Usuario usuario,
            RedirectAttributes redirectAttributes
    ) {
        try {
            usuarioServicio.crear(usuario);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario creado correctamente"
            );

            return "redirect:/usuarios";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/usuarios/crear";
        }
    }

    // MOSTRAR FORMULARIO DE EDICIÓN
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model
    ) {
        Usuario usuario = usuarioServicio.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado"
                ));

        model.addAttribute("usuario", usuario);
        model.addAttribute("tiposCliente", TipoCliente.values());

        return "usuarios/editar";
    }

    // ACTUALIZAR USUARIO
    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @ModelAttribute Usuario usuario,
            RedirectAttributes redirectAttributes
    ) {
        try {
            usuarioServicio.actualizar(id, usuario);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario actualizado correctamente"
            );

            return "redirect:/usuarios";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/usuarios";
        }
    }

    // ELIMINAR USUARIO
    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            usuarioServicio.eliminar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario eliminado correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/usuarios";
    }
}
