package com.tienda.repository;

import com.tienda.domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer>
{
    //Se crea una consulta derivada para obtener solo los registro de categorías activas
    public List<Producto> findByActivoTrue();
}
