package org.example.minimarket.service;

import org.springframework.http.HttpStatus;
import org.example.minimarket.model.Producto;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductoService {

    private final List<Producto> productos = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public synchronized Producto crearProducto(Producto producto){
        validarProducto(producto);

        producto.setId(idCounter.getAndIncrement());
        producto.setNombre(producto.getNombre().toUpperCase().trim());
        producto.setPrecio(producto.getPrecio() * 100);
        producto.setStock(producto.getStock());

        productos.add(producto);
        return producto;

    }

    public synchronized List<Producto> listarProductos() {
        return productos;
    }

    public synchronized Producto obtenerProductoPorId(Long id) {
        return productos.stream()
                .filter(p -> p.getId()
                        .equals(id))
                .findFirst()
                .orElse(null);
    }

    public synchronized Producto obtenerProductoPorNombre(String nombre) {
        return productos.stream()
                .filter(p -> p.getNombre().equals(nombre))
                .findFirst()
                .orElse(null);
    }

    public synchronized void eliminarProducto(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del producto es obligatorio");
        }

        boolean eliminado = productos.removeIf(p -> id.equals(p.getId()));

        if (!eliminado) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un producto con id: " + id);
        }
    }


    private void validarProducto (Producto producto){
        if(producto.getNombre() == null || producto.getNombre().isBlank()){
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio");
        }

        if(producto.getPrecio() == null || producto.getPrecio() < 0){
            throw new IllegalArgumentException("El precio del producto no puede ser negativo");
        }

        if(producto.getStock() == null || producto.getStock() <= 0){
            throw new IllegalArgumentException("El stock del producto no puede ser negativo o cero");

        }

    }

}
