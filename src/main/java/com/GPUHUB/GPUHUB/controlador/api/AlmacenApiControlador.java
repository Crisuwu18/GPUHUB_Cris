package com.GPUHUB.GPUHUB.controlador.api;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.GPUHUB.GPUHUB.dto.ProductoDTO;
import com.GPUHUB.GPUHUB.modelo.Almacen;
import com.GPUHUB.GPUHUB.modelo.Datos;
import com.GPUHUB.GPUHUB.modelo.Producto;
import com.GPUHUB.GPUHUB.modelo.Usuario;
import com.GPUHUB.GPUHUB.servicio.AlmacenServicio;
import com.GPUHUB.GPUHUB.servicio.ProductoServicio;
import com.GPUHUB.GPUHUB.servicio.UsuarioServicio;

@RestController
@RequestMapping("/api/almacenes")
public class AlmacenApiControlador {

    private final AlmacenServicio almacenServicio;
    private final UsuarioServicio usuarioServicio;
    private final ProductoServicio productoServicio;

    public AlmacenApiControlador(AlmacenServicio almacenServicio,
                                 UsuarioServicio usuarioServicio,
                                 ProductoServicio productoServicio) {
        this.almacenServicio = almacenServicio;
        this.usuarioServicio = usuarioServicio;
        this.productoServicio = productoServicio;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> obtenerTodosLosAlmacenes(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
        if (usuario == null || usuario.getTienda() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        List<Almacen> almacenes = almacenServicio.obtenerAlmacenesPorTienda(usuario.getTienda().getIdTienda());
        List<Map<String, Object>> respuesta = new ArrayList<>();
        for (Almacen almacen : almacenes) {
            Map<String, Object> item = new HashMap<>();
            item.put("id_almacen", almacen.getId_almacen());
            item.put("nombre", almacen.getNombre());
            item.put("direccion", almacen.getDireccion());
            item.put("productos", List.of());
            respuesta.add(item);
        }
        return ResponseEntity.ok(respuesta);
    }
    
    @PostMapping
    public ResponseEntity<?> crearAlmacen(
            @RequestBody Almacen almacen,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        try {
            Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
            if (usuario == null || usuario.getTienda() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Usuario no autorizado o no tiene una tienda asignada");
            }
            
            almacen.setTienda(usuario.getTienda());
            Almacen nuevoAlmacen = almacenServicio.guardarAlmacen(almacen);
            
            // Crear un DTO para la respuesta que solo incluya los campos necesarios
            return ResponseEntity.status(HttpStatus.CREATED).body(new AlmacenResponse(nuevoAlmacen));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al crear el almacén: " + e.getMessage());
        }
    }
    
    // Clase DTO para la respuesta
    @lombok.Data
    @lombok.AllArgsConstructor
    private static class AlmacenResponse {
        private Long id_almacen;
        private String nombre;
        private String direccion;
        
        public AlmacenResponse(Almacen almacen) {
            this.id_almacen = almacen.getId_almacen();
            this.nombre = almacen.getNombre();
            this.direccion = almacen.getDireccion();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarAlmacen(
            @PathVariable Long id,
            @RequestBody Almacen almacenActualizado,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        try {
            Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
            if (usuario == null || usuario.getTienda() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Usuario no autorizado o no tiene una tienda asignada");
            }
            
            Almacen almacenExistente = almacenServicio.obtenerAlmacenPorId(id);
            if (almacenExistente == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Verificar que el almacén pertenezca a la tienda del usuario
            if (!almacenExistente.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tiene permiso para modificar este almacén");
            }
            
            // Actualizar solo los campos que se pueden modificar, manteniendo los productos existentes
            almacenExistente.setNombre(almacenActualizado.getNombre());
            almacenExistente.setDireccion(almacenActualizado.getDireccion());
            
            // Guardar el almacén actualizado
            Almacen almacenActualizadoObj = almacenServicio.guardarAlmacen(almacenExistente);
            
            // Usar el mismo DTO para la respuesta
            return ResponseEntity.ok(new AlmacenResponse(almacenActualizadoObj));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al actualizar el almacén: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAlmacen(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
        if (usuario == null || usuario.getTienda() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Verificar que el almacén pertenezca a la tienda del usuario
        Almacen almacen = almacenServicio.obtenerAlmacenPorId(id);
        if (almacen == null || !almacen.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        almacenServicio.eliminarAlmacen(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Almacen> obtenerAlmacenPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
        if (usuario == null || usuario.getTienda() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Almacen almacen = almacenServicio.obtenerAlmacenPorId(id);
        if (almacen == null || !almacen.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        return ResponseEntity.ok(almacen);
    }
    
    @GetMapping("/{id}/productos/count")
    public ResponseEntity<Map<String, Integer>> contarProductosEnAlmacen(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
        if (usuario == null || usuario.getTienda() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Verificar que el almacén pertenezca a la tienda del usuario
        Almacen almacen = almacenServicio.obtenerAlmacenPorId(id);
        if (almacen == null || !almacen.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda())) {
            return ResponseEntity.notFound().build();
        }
        
        int count = productoServicio.contarProductosPorAlmacen(id);
        Map<String, Integer> response = new HashMap<>();
        response.put("count", count);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/productos")
    public ResponseEntity<?> obtenerProductosDeAlmacen(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        try {
            Usuario usuario = usuarioServicio.buscarPorCorreo(userDetails.getUsername());
            if (usuario == null || usuario.getTienda() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Usuario no autorizado o no tiene una tienda asignada");
            }
            
            Almacen almacen = almacenServicio.obtenerAlmacenPorId(id);
            if (almacen == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Verificar que el almacén pertenezca a la tienda del usuario
            if (!almacen.getTienda().getIdTienda().equals(usuario.getTienda().getIdTienda())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No tiene permiso para ver los productos de este almacén");
            }
            
            List<Producto> productos = productoServicio.obtenerProductosPorAlmacen(id);
            
            // Convertir a DTOs
            List<ProductoDTO> productosDTO = new ArrayList<>();
            for (Producto producto : productos) {
                // Obtener especificaciones y componentes
                List<Datos> especificaciones = producto.getDatos() != null ?
                    producto.getDatos().stream()
                        .filter(d -> d.getTipo() == 1)
                        .collect(Collectors.toList()) :
                    new ArrayList<>();
                    
                List<Datos> componentes = producto.getDatos() != null ?
                    producto.getDatos().stream()
                        .filter(d -> d.getTipo() == 0)
                        .collect(Collectors.toList()) :
                    new ArrayList<>();
                
                // Convertir la imagen a Base64 si existe
                String imgBase64 = null;
                if (producto.getImagen() != null && producto.getImagen().length > 0) {
                    imgBase64 = "data:image/jpeg;base64," + 
                              Base64.getEncoder().encodeToString(producto.getImagen());
                }
                
                // Crear DTO
                ProductoDTO dto = new ProductoDTO();
                dto.setId_producto(producto.getId_producto());
                dto.setMarcaEnsambladora(producto.getMarcaEnsambladora());
                dto.setMarcaTarjeta(producto.getMarcaTarjeta());
                dto.setModelo(producto.getModelo());
                dto.setNumeroSerie(producto.getNumeroSerie());
                dto.setDescripcion(producto.getDescripcion());
                dto.setEstado(producto.getEstado());
                dto.setIdAlmacen(producto.getAlmacen() != null ? producto.getAlmacen().getId_almacen() : null);
                dto.setEspecificaciones(especificaciones);
                dto.setComponentes(componentes);
                dto.setImagen(producto.getImagen());
                dto.setImagenBase64(imgBase64);
                
                productosDTO.add(dto);
            }
                
            return ResponseEntity.ok(productosDTO);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al obtener los productos del almacén: " + e.getMessage());
        }
    }
}
