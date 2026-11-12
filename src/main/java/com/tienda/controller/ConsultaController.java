package com.tienda.controller;

import com.tienda.domain.Producto;
import com.tienda.service.CategoriaService;
import com.tienda.service.ProductoService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequiredArgsConstructor
@RequestMapping("/consultas")
public class ConsultaController 
{
    //Se debe comunicar con la capa de servicio
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    
    @GetMapping("/{idCategoria}")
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
    
    //Se utiliza para mostrar la página inicial de consultas
    @GetMapping("/listado")
    public String listado(Model model)
    {
        var productos = productoService.getProductos(false);
        model.addAttribute("productos", productos);        
        
        return "consultas/listado";
    }       
    
    //Se llama la consulta derivada
    @PostMapping("/consultaDerivada")
    public String consultaDerivada(@RequestParam() double precioInf, @RequestParam() double precioSup, Model model)
    {
        var productos = productoService.consultaDerivada(precioInf, precioSup);
        model.addAttribute("productos", productos);      
        model.addAttribute("precioInf", precioInf);      
        model.addAttribute("precioSup", precioSup);      
        
        return "consultas/listado";
    }  
    
    //Se llama la consulta JPQL
    @PostMapping("/consultaJPQL")
    public String consultaJPQL(@RequestParam() double precioInf, @RequestParam() double precioSup, Model model)
    {
        var productos = productoService.consultaJPQL(precioInf, precioSup);
        model.addAttribute("productos", productos);      
        model.addAttribute("precioInf", precioInf);      
        model.addAttribute("precioSup", precioSup);      
        
        return "consultas/listado";
    } 
    
    //Se llama la consulta SQL
    @PostMapping("/consultaSQL")
    public String consultaSQL(@RequestParam() double precioInf, @RequestParam() double precioSup, Model model)
    {
        var productos = productoService.consultaSQL(precioInf, precioSup);
        model.addAttribute("productos", productos);      
        model.addAttribute("precioInf", precioInf);      
        model.addAttribute("precioSup", precioSup);      
        
        return "consultas/listado";
    } 
    
    // Práctica 2: Llamada a la consulta por filtro
    @PostMapping("/consultaPractica2")
    public String consultaPractica2(@RequestParam("filtro") String filtro, Model model) {

        var productos = productoService.consultaPractica2(filtro);
        model.addAttribute("productos", productos);
        model.addAttribute("filtro", filtro); // Para mantener el valor en el input

        return "consultas/listado";
    }
}
