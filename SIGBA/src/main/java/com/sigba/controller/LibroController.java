package com.sigba.controller;

import com.sigba.model.Libro;
import com.sigba.model.Resena;
import com.sigba.model.Usuario;
import com.sigba.repository.AutorRepository;
import com.sigba.repository.CategoriaRepository;
import com.sigba.repository.EditorialRepository;
import com.sigba.repository.IdiomaRepository;
import com.sigba.repository.UsuarioRepository;
import com.sigba.service.FavoritoService;
import com.sigba.service.LibroService;
import com.sigba.service.ResenaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/libros")
public class LibroController {

    @Autowired
    private LibroService libroService;

    @Autowired
    private FavoritoService favoritoService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ResenaService resenaService;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private EditorialRepository editorialRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private IdiomaRepository idiomaRepository;

    private void addFormAttributes(Model model) {
        model.addAttribute("autores", autorRepository.findAll());
        model.addAttribute("editoriales", editorialRepository.findAll());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("idiomas", idiomaRepository.findAll());
    }

    @PostMapping(value = "/resena", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> saveResena(@RequestBody Map<String, String> data, Authentication auth) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuario = usuarioRepository.findByCorreo(auth.getName()).orElseThrow();
            Libro libro = libroService.findById(Long.parseLong(data.get("libroId")));
            
            Resena resena = new Resena();
            resena.setUsuario(usuario);
            resena.setLibro(libro);
            resena.setCalificacion(Integer.parseInt(data.get("calificacion")));
            resena.setComentario(data.get("comentario"));
            
            resenaService.guardarResena(resena);
            
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping
    public String listLibros(Model model, 
                           @RequestParam(value="keyword", required=false) String keyword,
                           @RequestParam(value="categoria", required=false) String categoria,
                           @RequestParam(value="idioma", required=false) String idioma,
                           @RequestParam(value="favorito", required=false) Boolean favorito,
                           Authentication auth) {
        List<Libro> libros = libroService.searchAndFilter(keyword, categoria, idioma);

        Set<Long> favoritoIds = new HashSet<>();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            usuarioRepository.findByCorreo(auth.getName()).ifPresent(usuario -> {
                favoritoIds.addAll(favoritoService.findByUsuario(usuario.getCorreo()).stream()
                        .map(favoritoItem -> favoritoItem.getLibro().getId())
                        .collect(Collectors.toSet()));
            });
        }

        if (favorito != null && favorito) {
            libros = libros.stream()
                    .filter(libro -> favoritoIds.contains(libro.getId()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("libros", libros);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("idiomas", idiomaRepository.findAll());
        model.addAttribute("favoritoIds", favoritoIds);
        model.addAttribute("filterFavorito", favorito != null && favorito);

        return "libros/lista";
    }

    @GetMapping(value = "/detalles/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> getLibroDetalles(@PathVariable("id") Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Libro libro = libroService.findById(id);
            List<Map<String, Object>> resenas = resenaService.findByLibro(id).stream().map(r -> {
                Map<String, Object> resenaMap = new HashMap<>();
                resenaMap.put("id", r.getId());
                resenaMap.put("calificacion", r.getCalificacion());
                resenaMap.put("comentario", r.getComentario());
                resenaMap.put("fechaCreacion", r.getFechaCreacion() != null ? r.getFechaCreacion().toString() : null);
                resenaMap.put("usuario", r.getUsuario() != null ? r.getUsuario().getNombre() : "Usuario");
                return resenaMap;
            }).collect(Collectors.toList());

            Map<String, Object> libroMap = new HashMap<>();
            libroMap.put("id", libro.getId());
            libroMap.put("titulo", libro.getTitulo());
            libroMap.put("autor", libro.getAutor() != null ? Map.of("nombre", libro.getAutor().getNombre()) : null);
            libroMap.put("isbn", libro.getIsbn());
            libroMap.put("anio", libro.getAnio());
            libroMap.put("categoria", libro.getCategoria() != null ? Map.of("nombre", libro.getCategoria().getNombre()) : null);
            libroMap.put("idioma", libro.getIdioma() != null ? Map.of("nombre", libro.getIdioma().getNombre()) : null);
            libroMap.put("sinopsis", libro.getSinopsis());
            libroMap.put("portadaUrl", libro.getPortadaUrl());
            libroMap.put("cantidadDisponible", libro.getCantidadDisponible());
            libroMap.put("cantidadTotal", libro.getCantidadTotal());
            libroMap.put("calificacionPromedio", libro.getCalificacionPromedio());

            response.put("libro", libroMap);
            response.put("resenas", resenas);
            response.put("success", true);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping(value = "/favorito/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> toggleFavorito(@PathVariable("id") Long id, Authentication auth) {
        Map<String, Object> response = new HashMap<>();
        try {
            Usuario usuario = usuarioRepository.findByCorreo(auth.getName()).orElseThrow();
            Libro libro = libroService.findById(id);
            favoritoService.toggleFavorito(usuario, libro);
            response.put("success", true);
            response.put("esFavorito", favoritoService.esFavorito(usuario.getId(), id));
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/nuevo")
    public String showFormForAdd(Model model) {
        Libro libro = new Libro();
        model.addAttribute("libro", libro);
        addFormAttributes(model);
        return "libros/formulario";
    }

    @PostMapping("/guardar")
    public String saveLibro(@ModelAttribute("libro") Libro libro, 
                           @RequestParam(value = "copiasFisicas", defaultValue = "0") int copiasFisicas,
                           RedirectAttributes redirectAttrs) {
        try {
            // Generar ejemplares si es nuevo o se indicaron copias
            if (libro.getId() == null && copiasFisicas > 0) {
                java.util.List<com.sigba.model.Ejemplar> lista = new java.util.ArrayList<>();
                for (int i = 0; i < copiasFisicas; i++) {
                    com.sigba.model.Ejemplar e = new com.sigba.model.Ejemplar();
                    e.setLibro(libro);
                    e.setEstado("DISPONIBLE");
                    lista.add(e);
                }
                libro.setEjemplares(lista);
            }
            
            libroService.save(libro);
            redirectAttrs.addFlashAttribute("successMsg", "Libro guardado correctamente en el catálogo.");
            return "redirect:/libros";
            
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
            // Redirigir de vuelta al formulario según si es edición o nuevo
            if (libro.getId() != null) {
                return "redirect:/libros/editar/" + libro.getId();
            } else {
                return "redirect:/libros/nuevo";
            }
        }
    }

    @GetMapping("/editar/{id}")
    public String showFormForUpdate(@PathVariable("id") Long id, Model model) {
        Libro libro = libroService.findById(id);
        model.addAttribute("libro", libro);
        addFormAttributes(model);
        return "libros/formulario";
    }

    @GetMapping("/eliminar/{id}")
    public String deleteLibro(@PathVariable("id") Long id, RedirectAttributes redirectAttrs) {
        try {
            libroService.delete(id);
            redirectAttrs.addFlashAttribute("successMsg", "Libro eliminado correctamente.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/libros";
    }
}
