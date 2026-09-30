package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaService 
{
    //Se utiliza el repositorio de categoría
    private final CategoriaRepository categoriaRepository;
    
    @Transactional(readOnly=true)
    public List<Categoria> getCategorias(boolean activo)
    {
        if (activo) 
        {
            return categoriaRepository.findByActivoTrue();            
        }
        else
        {
            return categoriaRepository.findAll();
        }
    }
}
