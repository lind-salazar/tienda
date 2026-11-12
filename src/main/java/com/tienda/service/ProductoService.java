package com.tienda.service;

import com.tienda.domain.Producto;
import com.tienda.repository.ProductoRepository;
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
public class ProductoService {

    //Se utiliza el repositorio de producto
    private final ProductoRepository productoRepository;
    private final FirebaseStorageService firebaseStorageService;

    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activo) {
        if (activo) {  //Sólo quiero las productos activas...
            return productoRepository.findByActivoTrue();
        } else {  //Quiero todas las productos
            return productoRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    //Si el idProducto está vacío se inserta un registro, si tiene un valor... se actualiza
    @Transactional
    public void save(Producto producto, MultipartFile imagenFile) {
        producto = productoRepository.save(producto);
        if (imagenFile != null && !imagenFile.isEmpty()) {
            //Se guarda la imagren en el storage
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile,
                        "producto",
                        producto.getIdProducto());
                producto.setRutaImagen(rutaImagen);
                productoRepository.save(producto);
            } catch (IOException e) {
                log.warn("No fue posible almacenar la imagen de la producto ID: " + producto.getIdProducto(), e);
            }
        }
    }

    @Transactional
    public void delete(Integer idProducto) {
        //Primero se valida si existe el id que vamos a eliminar
        if (!productoRepository.existsById(idProducto)) {
            //Se lanza una excepción que no existe el id
            throw new IllegalArgumentException("La producto no existe: " + idProducto);
        }
        try {
            productoRepository.deleteById(idProducto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se pudo eliminar la producto: " + idProducto, e);
        }
    }

    //Se implementa el servicio de la consulta derivada
    @Transactional(readOnly = true)
    public List<Producto> consultaDerivada(double precioInf, double precioSup) {
        return productoRepository.findByPrecioBetweenOrderByPrecioAsc(precioInf, precioSup);
    }

    //Se implementa el servicio de la consulta JPQL
    @Transactional(readOnly = true)
    public List<Producto> consultaJPQL(double precioInf, double precioSup) {
        return productoRepository.consultaJPQL(precioInf, precioSup);
    }

    //Se implementa el servicio de la consulta SQL
    @Transactional(readOnly = true)
    public List<Producto> consultaSQL(double precioInf, double precioSup) {
        return productoRepository.consultaSQL(precioInf, precioSup);
    }

    // Práctica 2: Servicio para la búsqueda por filtro
    @Transactional(readOnly = true)
    public List<Producto> consultaPractica2(String filtro) {
        return productoRepository.consultaPractica2(filtro);
    }
}
