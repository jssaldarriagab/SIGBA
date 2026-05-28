package com.sigba.repository;

import com.sigba.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    
    @Query("SELECT l FROM Libro l LEFT JOIN l.autor a WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR l.isbn = :keyword")
    List<Libro> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT l FROM Libro l LEFT JOIN l.autor a LEFT JOIN l.categoria c LEFT JOIN l.idioma i WHERE " +
           "(LOWER(l.titulo) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR :keyword IS NULL) AND " +
           "(:categoria IS NULL OR LOWER(c.nombre) = LOWER(:categoria)) AND " +
           "(:idioma IS NULL OR LOWER(i.nombre) = LOWER(:idioma))")
    List<Libro> searchAndFilter(@Param("keyword") String keyword, @Param("categoria") String categoria, @Param("idioma") String idioma);

    @Query("SELECT l FROM Libro l JOIN l.categoria c WHERE LOWER(c.nombre) = LOWER(:categoria)")
    List<Libro> findByCategoria(@Param("categoria") String categoria);

    @Query("SELECT l FROM Libro l JOIN l.idioma i WHERE LOWER(i.nombre) = LOWER(:idioma)")
    List<Libro> findByIdioma(@Param("idioma") String idioma);

    @Query("SELECT p.ejemplar.libro FROM Prestamo p GROUP BY p.ejemplar.libro ORDER BY COUNT(p) DESC")
    List<Libro> findTop10MostBorrowed(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT l FROM Libro l WHERE l.id NOT IN (SELECT p.ejemplar.libro.id FROM Prestamo p)")
    List<Libro> findDeadStock();

    boolean existsByIsbn(String isbn);
}
