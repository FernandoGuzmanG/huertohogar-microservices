package com.microservice.productos.config;

import com.microservice.productos.model.CategoriaProducto;
import com.microservice.productos.model.EstadoProducto;
import com.microservice.productos.model.Producto;
import com.microservice.productos.repository.CategoriaProductoRepository;
import com.microservice.productos.repository.EstadoProductoRepository;
import com.microservice.productos.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class DatabaseLoader {

    @Bean
    public CommandLineRunner initDatabase(
            ProductoRepository productoRepository,
            CategoriaProductoRepository categoriaRepository,
            EstadoProductoRepository estadoRepository) {

        return args -> {

            EstadoProducto disponible = new EstadoProducto(null, "Disponible", null);

            disponible = estadoRepository.save(disponible);

            Map<String, CategoriaProducto> categoriasMap = new HashMap<>();

            CategoriaProducto frutas = categoriaRepository.save(new CategoriaProducto(null, "frutas", "Frutas Frescas", null));
            categoriasMap.put("Frutas Frescas", frutas);

            CategoriaProducto verduras = categoriaRepository.save(new CategoriaProducto(null, "verduras", "Verduras Orgánicas", null));
            categoriasMap.put("Verduras Orgánicas", verduras);

            CategoriaProducto organicos = categoriaRepository.save(new CategoriaProducto(null, "organicos", "Productos Orgánicos", null));
            categoriasMap.put("Productos Orgánicos", organicos);

            CategoriaProducto lacteos = categoriaRepository.save(new CategoriaProducto(null, "lacteos", "Productos Lácteos", null));
            categoriasMap.put("Productos Lácteos", lacteos);

            System.out.println("Categorías y Estados cargados.");

            // 3. CREAR Y GUARDAR PRODUCTOS
            List<Producto> productos = List.of(
                    new Producto(
                            "FR001",
                            "Manzanas Fuji",
                            "Manzanas Fuji crujientes y dulces, cultivadas en el Valle del Maule. Perfectas para meriendas saludables o como ingrediente en postres. Estas manzanas son conocidas por su textura firme y su sabor equilibrado entre dulce y ácido.",
                            1200, // Precio
                            "kilo", // Unidad de Medida (Asumido como String)
                            150, // Stock
                            "Valle del Maule",
                            "https://freshmate.cl/cdn/shop/files/manzanas_fuji_en_bowl_de_madera_21_11zon.webp?v=1724716431",
                            categoriasMap.get("Frutas Frescas"),
                            disponible
                    ),
                    new Producto(
                            "FR002",
                            "Naranjas Valencia",
                            "Jugosas y ricas en vitamina C, estas naranjas Valencia son ideales para zumos frescos y refrescantes. Cultivadas en condiciones climáticas óptimas que aseguran su dulzura y jugosidad.",
                            1000,
                            "kilo",
                            200,
                            "Región de Coquimbo",
                            "https://www.fetasoller.com/userFiles/Image/Shop/Artikel/Fruechte_Gemuese/Zitrusfruechte/Orangen/00016_valencia.jpg",
                            categoriasMap.get("Frutas Frescas"),
                            disponible
                    ),
                    new Producto(
                            "FR003",
                            "Plátanos Cavendish",
                            "Plátanos maduros y dulces, perfectos para el desayuno o como snack energético. Estos plátanos son ricos en potasio y vitaminas, ideales para mantener una dieta equilibrada.",
                            800,
                            "kilo",
                            250,
                            "Región de Arica y Parinacota",
                            "https://bananotecnia.com/wp-content/uploads/2020/03/Banana_Filipino_Australia-800x445.jpg",
                            categoriasMap.get("Frutas Frescas"),
                            disponible
                    ),
                    new Producto(
                            "VR001",
                            "Zanahorias Orgánicas",
                            "Zanahorias crujientes cultivadas sin pesticidas en la Región de O'Higgins. Excelente fuente de vitamina A y fibra, ideales para ensaladas, jugos o como snack saludable.",
                            900,
                            "kilo",
                            100,
                            "Región de O'Higgins",
                            "https://organicocr.store/wp-content/uploads/2018/04/zanahoria.jpg",
                            categoriasMap.get("Verduras Orgánicas"),
                            disponible
                    ),
                    new Producto(
                            "VR002",
                            "Espinacas Frescas",
                            "Espinacas frescas y nutritivas, perfectas para ensaladas y batidos verdes. Estas espinacas son cultivadas bajo prácticas orgánicas que garantizan su calidad y valor nutricional.",
                            700,
                            "bolsa de 500g",
                            80,
                            "Región Metropolitana",
                            "https://dehesaelmilagro.com/cdn/shop/articles/99764165b6ebca200d3fd032b7332e08.jpg?v=1551868691",
                            categoriasMap.get("Verduras Orgánicas"),
                            disponible
                    ),
                    new Producto(
                            "VR003",
                            "Pimientos Tricolores",
                            "Pimientos rojos, amarillos y verdes, ideales para salteados y platos coloridos. Ricos en antioxidantes y vitaminas, estos pimientos añaden un toque vibrante y saludable a cualquier receta.",
                            1500,
                            "kilo",
                            120,
                            "Región de Valparaíso",
                            "https://www.gardentech.com/-/media/project/oneweb/gardentech/images/blog/growing-your-own-bell-peppers/growing_peppers-header.jpg",
                            categoriasMap.get("Verduras Orgánicas"),
                            disponible
                    ),
                    new Producto(
                            "PO001",
                            "Miel Orgánica",
                            "Miel pura y orgánica producida por apicultores locales. Rica en antioxidantes y con un sabor inigualable, perfecta para endulzar de manera natural tus comidas y bebidas.",
                            5000,
                            "frasco de 500g",
                            50,
                            "Región de La Araucanía",
                            "https://cdn.tremus.cl/wp-content/uploads/2018/10/MIEL.jpg",
                            categoriasMap.get("Productos Orgánicos"),
                            disponible
                    ),
                    new Producto(
                            "PO003",
                            "Quinua Orgánica",
                            "Quinua orgánica de alta calidad, rica en proteínas y minerales. Perfecta para ensaladas, guisos y como acompañamiento saludable.",
                            3500,
                            "kilo",
                            75,
                            "Región de Tarapacá",
                            "https://www.siempresaludable.cl/wp-content/uploads/2025/06/Manare_QuinoaOrganica400g6.jpg",
                            categoriasMap.get("Productos Orgánicos"),
                            disponible
                    ),
                    new Producto(
                            "PL001",
                            "Leche Entera",
                            "Leche entera fresca de granjas locales. Rica en calcio y nutrientes esenciales, perfecta para toda la familia.",
                            1800,
                            "litro",
                            100,
                            "Región de Los Lagos",
                            "https://www.recetasnestle.cl/sites/default/files/2024-04/jarra-vaso-tipo-leche_0.jpg",
                            categoriasMap.get("Productos Lácteos"),
                            disponible
                    )
            );

            productoRepository.saveAll(productos);
            System.out.println("Productos precargados: " + productos.size());
        };
    }
}