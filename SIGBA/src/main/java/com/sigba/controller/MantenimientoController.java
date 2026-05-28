package com.sigba.controller;

import com.sigba.model.Autor;
import com.sigba.model.Categoria;
import com.sigba.model.Editorial;
import com.sigba.model.Idioma;
import com.sigba.repository.AutorRepository;
import com.sigba.repository.CategoriaRepository;
import com.sigba.repository.EditorialRepository;
import com.sigba.repository.IdiomaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/mantenimiento")
@PreAuthorize("hasRole('ADMIN')")
public class MantenimientoController {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private EditorialRepository editorialRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private IdiomaRepository idiomaRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("autores", autorRepository.findAll());
        model.addAttribute("editoriales", editorialRepository.findAll());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("idiomas", idiomaRepository.findAll());
        return "admin/mantenimiento";
    }

    // CRUD Autores
    @PostMapping("/autor/guardar")
    public String guardarAutor(@ModelAttribute Autor autor, RedirectAttributes redirectAttrs) {
        autorRepository.save(autor);
        redirectAttrs.addFlashAttribute("successMsg", "Autor guardado correctamente.");
        return "redirect:/admin/mantenimiento";
    }

    @GetMapping("/autor/eliminar/{id}")
    public String eliminarAutor(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            autorRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("successMsg", "Autor eliminado.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "No se puede eliminar el autor porque tiene libros asociados.");
        }
        return "redirect:/admin/mantenimiento";
    }

    // CRUD Editoriales
    @PostMapping("/editorial/guardar")
    public String guardarEditorial(@ModelAttribute Editorial editorial, RedirectAttributes redirectAttrs) {
        editorialRepository.save(editorial);
        redirectAttrs.addFlashAttribute("successMsg", "Editorial guardada correctamente.");
        return "redirect:/admin/mantenimiento";
    }

    @GetMapping("/editorial/eliminar/{id}")
    public String eliminarEditorial(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            editorialRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("successMsg", "Editorial eliminada.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "No se puede eliminar la editorial porque tiene libros asociados.");
        }
        return "redirect:/admin/mantenimiento";
    }

    // CRUD Categorias
    @PostMapping("/categoria/guardar")
    public String guardarCategoria(@ModelAttribute Categoria categoria, RedirectAttributes redirectAttrs) {
        categoriaRepository.save(categoria);
        redirectAttrs.addFlashAttribute("successMsg", "Categoría guardada correctamente.");
        return "redirect:/admin/mantenimiento";
    }

    @GetMapping("/categoria/eliminar/{id}")
    public String eliminarCategoria(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            categoriaRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("successMsg", "Categoría eliminada.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "No se puede eliminar la categoría porque tiene libros asociados.");
        }
        return "redirect:/admin/mantenimiento";
    }

    // CRUD Idiomas
    @PostMapping("/idioma/guardar")
    public String guardarIdioma(@ModelAttribute Idioma idioma, RedirectAttributes redirectAttrs) {
        idiomaRepository.save(idioma);
        redirectAttrs.addFlashAttribute("successMsg", "Idioma guardado correctamente.");
        return "redirect:/admin/mantenimiento";
    }

    @GetMapping("/idioma/eliminar/{id}")
    public String eliminarIdioma(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            idiomaRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("successMsg", "Idioma eliminado.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMsg", "No se puede eliminar el idioma porque tiene libros asociados.");
        }
        return "redirect:/admin/mantenimiento";
    }
}
