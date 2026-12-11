
package com.gorrashop.gorra_shop.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;

import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.dto.CapDto;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Cap;
import com.gorrashop.gorra_shop.model.Category;

import com.gorrashop.gorra_shop.repository.CapRepository;
import com.gorrashop.gorra_shop.repository.CategoryRepository;
import com.gorrashop.gorra_shop.repository.OrderRepository;

@Service
public class CapService {

    private final CapRepository capRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    // Inyeccion de dependencias
    public CapService(
            CapRepository capRepository,
            CategoryRepository categoryRepository,
            OrderRepository orderRepository) {

        this.capRepository = capRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
    }

    // Consultar todas las gorras
    public List<Cap> findAll() {

        return capRepository.findAll();
    }

    // Consultar productos del catalogo publico
    public List<Cap> findActive() {

        return filterVisible(
            capRepository.findByActiveTrue()
        );
    }

    // Consultar gorra por ID
    public Cap findById(String id) {

        ObjectId objectId = parseObjectId(id);

        return capRepository.findById(objectId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Gorra no encontrada: " + id
                )
            );
    }

    // Registrar una gorra
    public Cap create(CapDto dto) {

        Category category = findCategory(
            dto.categoryId()
        );

        validateActiveCategory(category, dto.active());

        Cap cap = new Cap();

        applyData(cap, dto, category);

        return capRepository.save(cap);
    }

    // Actualizar una gorra
    public Cap update(String id, CapDto dto) {

        Cap cap = findById(id);

        Category category = findCategory(
            dto.categoryId()
        );

        validateActiveCategory(category, dto.active());

        applyData(cap, dto, category);

        return capRepository.save(cap);
    }

    // Activar o desactivar una gorra
    public Cap changeStatus(String id, boolean active) {

        Cap cap = findById(id);

        if (active) {

            Category category = findCategory(
                cap.getCategoryId().toHexString()
            );

            validateActiveCategory(category, true);
        }

        cap.setActive(active);

        return capRepository.save(cap);
    }

    // Eliminar una gorra
    public void delete(String id) {

        Cap cap = findById(id);

        if (orderRepository.existsByProductsCapId(
                cap.getId())) {

            throw new ConflictException(
                "No se puede eliminar una gorra "
                + "que tiene pedidos asociados"
            );
        }

        capRepository.delete(cap);
    }

    // Buscar gorras por nombre
    public List<Cap> searchByName(String name) {

        validateSearch(name);

        return filterVisible(
            capRepository.findByNameContainingIgnoreCase(
                name.trim()
            )
        );
    }


// Buscar productos por nombre o marca
public List<Cap> searchByNameOrBrand(String search) {

    validateSearch(search);

    String safeSearch =
        java.util.regex.Pattern.quote(search.trim());

    return filterVisible(
        capRepository.searchByNameOrBrand(safeSearch)
    );
}


    // Buscar gorras por marca
    public List<Cap> searchByBrand(String brand) {

        validateSearch(brand);

        return filterVisible(
            capRepository.findByBrandIgnoreCase(
                brand.trim()
            )
        );
    }

    // Consultar gorras por categoria
    public List<Cap> findByCategory(String categoryId) {

        Category category = findCategory(categoryId);

        return filterVisible(
            capRepository.findByCategoryIdAndActiveTrue(
                category.getId()
            )
        );
    }

    // Filtrar gorras por rango de precios
    public List<Cap> findByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        validatePriceRange(minPrice, maxPrice);

        return filterVisible(
            capRepository
                .findByPriceGreaterThanEqualAndPriceLessThanEqual(
                    minPrice,
                    maxPrice
                )
        );
    }

    // Filtrar por categoria y rango de precios
    public List<Cap> findByCategoryAndPriceRange(
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        Category category = findCategory(categoryId);

        validatePriceRange(minPrice, maxPrice);

        return filterVisible(
            capRepository
                .findByCategoryIdAndPriceGreaterThanEqualAndPriceLessThanEqual(
                    category.getId(),
                    minPrice,
                    maxPrice
                )
        );
    }

    // Ordenar precios de menor a mayor
    public List<Cap> findByPriceAsc() {

        return filterVisible(
            capRepository.findByActiveTrueOrderByPriceAsc()
        );
    }

    // Ordenar precios de mayor a menor
    public List<Cap> findByPriceDesc() {

        return filterVisible(
            capRepository.findByActiveTrueOrderByPriceDesc()
        );
    }

    // Consultar productos con pocas existencias
    public List<Cap> findLowStock(Integer stock) {

        if (stock == null || stock < 0) {

            throw new BadRequestException(
                "La cantidad de stock no puede ser negativa"
            );
        }

        return capRepository.findByStockLessThanEqual(
            stock
        );
    }

    // Copiar los datos del DTO al modelo
    private void applyData(
            Cap cap,
            CapDto dto,
            Category category) {

        cap.setName(dto.name().trim());
        cap.setDescription(dto.description().trim());
        cap.setBrand(dto.brand().trim());
        cap.setPrice(dto.price());
        cap.setStock(dto.stock());
        cap.setCategoryId(category.getId());
        cap.setImage(dto.image());
        cap.setActive(dto.active());
    }

    // Consultar y validar la existencia de una categoria
    private Category findCategory(String id) {

        ObjectId objectId = parseObjectId(id);

        return categoryRepository.findById(objectId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Categoria no encontrada: " + id
                )
            );
    }

    // Validar que una gorra activa tenga categoria activa
    private void validateActiveCategory(
            Category category,
            boolean active) {

        if (active
                && !Boolean.TRUE.equals(category.getActive())) {

            throw new ConflictException(
                "No se puede activar una gorra "
                + "con una categoria inactiva"
            );
        }
    }

    // Filtrar productos visibles en el catalogo
    private List<Cap> filterVisible(List<Cap> caps) {

        Set<ObjectId> activeCategories =
            categoryRepository.findByActiveTrue()
                .stream()
                .map(Category::getId)
                .collect(Collectors.toSet());

        return caps.stream()
            .filter(cap ->
                Boolean.TRUE.equals(cap.getActive())
            )
            .filter(cap ->
                activeCategories.contains(
                    cap.getCategoryId()
                )
            )
            .toList();
    }

    // Validar rangos de precios
    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (minPrice == null || maxPrice == null) {

            throw new BadRequestException(
                "Debes proporcionar ambos precios"
            );
        }

        if (minPrice.signum() < 0
                || maxPrice.signum() < 0) {

            throw new BadRequestException(
                "Los precios no pueden ser negativos"
            );
        }

        if (minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException(
                "El precio minimo no puede ser "
                + "mayor al precio maximo"
            );
        }
    }

    // Validar textos de busqueda
    private void validateSearch(String value) {

        if (value == null || value.isBlank()) {

            throw new BadRequestException(
                "El texto de busqueda no puede estar vacio"
            );
        }
    }

    // Validar identificadores MongoDB
    private ObjectId parseObjectId(String id) {

        if (id == null || !ObjectId.isValid(id)) {

            throw new BadRequestException(
                "El identificador no es valido"
            );
        }

        return new ObjectId(id);
    }
}
