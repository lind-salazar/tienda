package com.tienda.repository;

import com.tienda.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    //Se crea una consulta derivada para obtener solo los registro de categorías activas
    public List<Producto> findByActivoTrue();

    //Se crea una consulta derivada para recuperar los productos que están en un rango de precios
    public List<Producto> findByPrecioBetweenOrderByPrecioAsc(double precioInf, double precioSup);

    //Se crea una consulta JPQL para recuperar los productos que están en un rango de precios
    @Query(value = "SELECT p FROM Producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaJPQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);

    //Se crea una consulta SQL para recuperar los productos que están en un rango de precios
    @Query(nativeQuery = true, value = "SELECT * FROM producto p WHERE p.precio BETWEEN :precioInf AND :precioSup ORDER BY p.precio ASC")
    public List<Producto> consultaSQL(@Param("precioInf") double precioInf, @Param("precioSup") double precioSup);

    // Práctica 2: Búsqueda avanzada por palabra clave en descripción o detalle
    @Query(nativeQuery = true, value
            = "SELECT * FROM producto p "
            + "WHERE (p.descripcion LIKE CONCAT('%', :filtro, '%') "
            + "OR p.detalle LIKE CONCAT('%', :filtro, '%')) "
            + "AND p.activo = true "
            + "ORDER BY p.descripcion ASC")
    public List<Producto> consultaPractica2(@Param("filtro") String filtro);
}
