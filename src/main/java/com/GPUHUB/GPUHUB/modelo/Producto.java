package com.GPUHUB.GPUHUB.modelo;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "producto")
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "id_producto"
)
public class Producto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_producto;
    
    @Column(name = "marca_ensambladora", nullable = false)
    private String marcaEnsambladora;
    
    @Column(name = "marca_tarjeta", nullable = false)
    private String marcaTarjeta;
    
    @Column(name = "numero_serie", nullable = false)
    private String numeroSerie;

    @Column(name ="stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column (name = "precio", nullable = false)
    private Double precio;

    @Column(nullable = false)
    private String modelo;
    
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imagen; // Almacena la imagen como un arreglo de bytes
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(nullable = false)
    private String estado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_almacen", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JsonBackReference
    private Almacen almacen;
    
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Datos> datos = new ArrayList<>();
    
    public Long getId_producto() {
        return id_producto;
    }

    public String getMarcaEnsambladora() {
        return marcaEnsambladora;
    }

    public String getMarcaTarjeta() {
        return marcaTarjeta;
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public String getModelo() {
        return modelo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public Almacen getAlmacen() {
        return almacen;
    }

    public List<Datos> getDatos() {
        return datos;
    }

    public void setDatos(List<Datos> datos) {
        this.datos = datos;
    }

    // Método para establecer la imagen
    public void setImagen(byte[] imagen) {
        this.imagen = imagen;
    }
    
    // Método para obtener la imagen
    public byte[] getImagen() {
        return this.imagen;
    }
    public void setPrecio(Double precio) {
        this.precio = precio;
    }
    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }
    
}
