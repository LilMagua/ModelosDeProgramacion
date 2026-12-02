
package com.cineandes.web.controladores;

import com.cineandes.dominio.compras.Compra;
import com.cineandes.dominio.compras.DetalleCompra;
import com.cineandes.dominio.compras.Entrada;
import com.cineandes.dominio.confiteria.ProductoAdicional;
import com.cineandes.dominio.confiteria.ProductoBase;
import com.cineandes.dominio.confiteria.ProductoCatalogo;
import com.cineandes.dominio.confiteria.ProductoConfiteria;
import com.cineandes.dominio.repositorios.UsuarioRepositorio;
import com.cineandes.servicios.CompraServicio;
import com.cineandes.servicios.FuncionServicio;
import com.cineandes.servicios.ProductoCatalogoServicio;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/compras")
public class ComprasControlador {

    private final CompraServicio compraServicio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final FuncionServicio funcionServicio;
    private final ProductoCatalogoServicio productoCatalogoServicio;

    public ComprasControlador(
            CompraServicio compraServicio,
            UsuarioRepositorio usuarioRepositorio,
            FuncionServicio funcionServicio,
            ProductoCatalogoServicio productoCatalogoServicio
    ) {
        this.compraServicio = compraServicio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.funcionServicio = funcionServicio;
        this.productoCatalogoServicio = productoCatalogoServicio;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("compras", compraServicio.listarTodas());

        return "compras/listar";
    }

    @GetMapping("/crear")
    public String mostrarFormularioCrear(Model model) {

        model.addAttribute("usuarios", usuarioRepositorio.listarTodos());
        model.addAttribute("funciones", funcionServicio.listarTodas());

        model.addAttribute(
                "productosCatalogo",
                productoCatalogoServicio.listarTodos()
        );

        return "compras/crear";
    }

    @PostMapping
    public String crear(
            @RequestParam Long clienteId,
            @RequestParam Long funcionId,
            @RequestParam List<String> asientos,
            @RequestParam(required = false) List<String> productosIds,
            @RequestParam(required = false) List<String> combosIds,
            @RequestParam(required = false) List<Integer> cantidades,
            RedirectAttributes redirectAttributes
    ) {

        try {

            // Crear las entradas de la compra.
            List<Entrada> entradas = new ArrayList<>();

            for (String asiento : asientos) {
                entradas.add(new Entrada(null, asiento, BigDecimal.ZERO));
            }

            // Crear los detalles de confitería.
            List<DetalleCompra> detalles = new ArrayList<>();

            if (productosIds != null) {

                for (int i = 0; i < productosIds.size(); i++) {

                    String productoId = productosIds.get(i);

                    String comboId = "";

                    if (combosIds != null && i < combosIds.size()) {
                        comboId = combosIds.get(i);
                    }

                    // Si no seleccionó producto ni combo, omitir esta fila.
                    boolean tieneProducto =
                            productoId != null && !productoId.isBlank();

                    boolean tieneCombo =
                            comboId != null && !comboId.isBlank();

                    if (!tieneProducto && !tieneCombo) {
                        continue;
                    }

                    ProductoConfiteria producto = null;

                    // Agregar el producto si fue seleccionado.
                    if (tieneProducto) {

                        ProductoCatalogo productoCatalogo =
                                productoCatalogoServicio.buscarPorId(
                                        Long.valueOf(productoId)
                                ).orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "El producto seleccionado no existe"
                                        )
                                );

                        producto = new ProductoBase(
                                productoCatalogo.getNombre(),
                                productoCatalogo.getPrecio()
                        );
                    }

                    // Agregar el combo o adicional si fue seleccionado.
                    if (tieneCombo) {

                        ProductoCatalogo comboCatalogo =
                                productoCatalogoServicio.buscarPorId(
                                        Long.valueOf(comboId)
                                ).orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "El combo seleccionado no existe"
                                        )
                                );

                        if (producto == null) {

                            producto = new ProductoBase(
                                    comboCatalogo.getNombre(),
                                    comboCatalogo.getPrecio()
                            );

                        } else {

                            producto = new ProductoAdicional(
                                    producto,
                                    comboCatalogo.getNombre(),
                                    comboCatalogo.getPrecio()
                            );
                        }
                    }

                    // Obtener la cantidad seleccionada.
                    Integer cantidad = 1;

                    if (cantidades != null && i < cantidades.size()) {
                        cantidad = cantidades.get(i);
                    }

                    if (cantidad == null || cantidad < 1) {
                        throw new IllegalArgumentException(
                                "La cantidad debe ser mayor que cero"
                        );
                    }

                    // Guardar el detalle de confitería.
                    detalles.add(new DetalleCompra(
                            null,
                            producto.getNombre(),
                            cantidad,
                            producto.getPrecio(),
                            producto.getPrecio().multiply(
                                    BigDecimal.valueOf(cantidad)
                            )
                    ));
                }
            }

            // Registrar la compra.
            compraServicio.crear(
                    clienteId,
                    funcionId,
                    entradas,
                    detalles
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Compra registrada correctamente"
            );

            return "redirect:/compras";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/compras/crear";
        }
    }
        // Confirmar una compra desde el navegador.
    @PostMapping("/{id}/confirmar")
    public String confirmar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        try {

            compraServicio.confirmar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Compra confirmada correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/compras";
    }

    // Cancelar una compra desde el navegador.
    @PostMapping("/{id}/cancelar")
    public String cancelar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        try {

            compraServicio.cancelar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Compra cancelada correctamente"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/compras";
    }
}
