package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.dtos.LibroRequestDTO;
import com.cibertec.dawit2.dtos.LibroResponseDTO;
import com.cibertec.dawit2.dtos.ReservaRequestDTO;
import com.cibertec.dawit2.exceptions.CantidadInvalidaException;
import com.cibertec.dawit2.exceptions.IsbnDuplicadoException;
import com.cibertec.dawit2.exceptions.LibroNoEncontradoException;
import com.cibertec.dawit2.exceptions.SinStockException;
import com.cibertec.dawit2.exceptions.StockInsuficienteException;
import com.cibertec.dawit2.mappers.LibroMapper;
import com.cibertec.dawit2.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/libros")
@RequiredArgsConstructor
public class LibroViewController {

    private final ILibroService iLibroService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("libros", iLibroService.listar());
        return "libros/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return formulario(model, LibroRequestDTO.builder().build(), false, "/libros/guardar");
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("libro") LibroRequestDTO dto,
                          BindingResult resultado,
                          Model model,
                          RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return formulario(model, dto, false, "/libros/guardar");
        }
        try {
            iLibroService.registrar(dto);
            redireccion.addFlashAttribute("mensajeExito", "Libro registrado correctamente.");
            return "redirect:/libros";
        } catch (IsbnDuplicadoException ex) {
            resultado.rejectValue("isbn", "isbn.duplicado", ex.getMessage());
            return formulario(model, dto, false, "/libros/guardar");
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redireccion) {
        try {
            LibroResponseDTO encontrado = iLibroService.buscarPorId(id);
            return formulario(model, LibroMapper.toRequest(encontrado), true, "/libros/actualizar/" + id);
        } catch (LibroNoEncontradoException ex) {
            redireccion.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/libros";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("libro") LibroRequestDTO dto,
                             BindingResult resultado,
                             Model model,
                             RedirectAttributes redireccion) {
        if (resultado.hasErrors()) {
            return formulario(model, dto, true, "/libros/actualizar/" + id);
        }
        try {
            iLibroService.actualizar(id, dto);
            redireccion.addFlashAttribute("mensajeExito", "Libro actualizado correctamente.");
            return "redirect:/libros";
        } catch (IsbnDuplicadoException ex) {
            resultado.rejectValue("isbn", "isbn.duplicado", ex.getMessage());
            return formulario(model, dto, true, "/libros/actualizar/" + id);
        } catch (LibroNoEncontradoException ex) {
            redireccion.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/libros";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redireccion) {
        try {
            iLibroService.eliminar(id);
            redireccion.addFlashAttribute("mensajeExito", "Libro eliminado correctamente.");
        } catch (LibroNoEncontradoException ex) {
            redireccion.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/libros";
    }

    @PostMapping("/reservar/{id}")
    public String reservar(@PathVariable Long id,
                           @RequestParam(name = "cantidad", required = false) Integer cantidad,
                           RedirectAttributes redireccion) {
        try {
            iLibroService.reservar(id, ReservaRequestDTO.builder().cantidad(cantidad).build());
            redireccion.addFlashAttribute("mensajeExito", "Reserva realizada correctamente.");
        } catch (LibroNoEncontradoException | CantidadInvalidaException
                 | SinStockException | StockInsuficienteException ex) {
            redireccion.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/libros";
    }

    private String formulario(Model model, LibroRequestDTO libro, boolean modoEdicion, String urlAccion) {
        model.addAttribute("libro", libro);
        model.addAttribute("modoEdicion", modoEdicion);
        model.addAttribute("urlAccion", urlAccion);
        model.addAttribute("titulo", modoEdicion ? "Editar libro" : "Nuevo libro");
        return "libros/formulario";
    }
}
