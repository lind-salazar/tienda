package com.tienda.controller;

import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor

public class IndexController 
{
    //Se debe comunicar con la capa de servicio
    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    @GetMapping("/")
    public String muestraIndex(Model model)
    {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);
        
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);
        
        return "index";
    }
    
    @GetMapping("/consultas/{idCategoria}")
    public String muestraProductosEnIndex(@PathVariable("idCategoria") Integer idCategoria, Model model)
    {
        model.addAttribute("idCategoriaActual", idCategoria);
        var categoriaOpt = categoriaService.getCategoria(idCategoria);
        
        if(categoriaOpt.isEmpty())
        {
            model.addAttribute("productos", java.util.Collections.EMPTY_LIST);
        }
        else
        {
            var productos = categoriaOpt.get().getProductos();
            model.addAttribute("productos", productos);
        }              
        
        var categorias = categoriaService.getCategorias(true);
        model.addAttribute("categorias", categorias);
        
        return "index";
    }
}
