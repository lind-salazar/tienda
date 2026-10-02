package com.tienda.service;
 
import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
 
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaService {
 
    //Se utiliza el repositorio de categoria
    private final CategoriaRepository categoriaRepository;
    private final FirebaseStorageService firebaseStorageService;
 
    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(boolean activo) 
    {
        if (activo) {  //Sólo quiero las categorias activas...
            return categoriaRepository.findByActivoTrue();
        } else {  //Quiero todas las categorias
            return categoriaRepository.findAll();
        }
    }
 
    @Transactional(readOnly = true)
    public Optional<Categoria> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }
 
    //Si el idCategoria está vacío se inserta un registro, si tiene un valor... se actualiza
    @Transactional
    public void save(Categoria categoria, MultipartFile imagenFile) {
        categoria = categoriaRepository.save(categoria);
        if (imagenFile != null && !imagenFile.isEmpty()) {
            //Se guarda la imagren en el storage
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile,
                        "categoria",
                        categoria.getIdCategoria());
                categoria.setRutaImagen(rutaImagen);
                categoriaRepository.save(categoria);
            } catch (IOException e) {
                log.warn("No fue posible almacenar la imagen de la categoria ID: " + categoria.getIdCategoria(), e);
            }
        }
    }
 
    @Transactional
    public void delete(Integer idCategoria) {
        //Primero se valida si existe el id que vamos a eliminar
        if (!categoriaRepository.existsById(idCategoria)) {
            //Se lanza una excepción que no existe el id
            throw new IllegalArgumentException("La categoria no existe: " + idCategoria);
        }
        try {
            categoriaRepository.deleteById(idCategoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se pudo eliminar la categoria: " + idCategoria, e);
        }
    }
}