
package com.gorrashop.gorra_shop.service;

import java.util.List;

import org.bson.types.ObjectId;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.dto.CategoryDto;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.Category;

import com.gorrashop.gorra_shop.repository.CategoryRepository;
import com.gorrashop.gorra_shop.repository.CapRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CapRepository capRepository;

    // Inyeccion de dependencias
    public CategoryService(
            CategoryRepository categoryRepository,
            CapRepository capRepository) {

        this.categoryRepository = categoryRepository;
        this.capRepository = capRepository;
    }

    // Consultar todas las categorias
    public List<Category> findAll() {

        return categoryRepository.findAll();
    }

    // Consultar categorias activas
    public List<Category> findActive() {

        return categoryRepository.findByActiveTrue();
    }

    // Consultar categoria por ID
    public Category findById(String id) {

        ObjectId objectId = parseObjectId(id);

        return categoryRepository.findById(objectId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Categoria no encontrada: " + id
                )
            );
    }

    // Buscar categorias por nombre
    public List<Category> searchByName(String name) {

        if (name == null || name.isBlank()) {

            throw new BadRequestException(
                "El nombre de busqueda no puede estar vacio"
            );
        }

        return categoryRepository
            .findByNameContainingIgnoreCase(name.trim());
    }

    // Registrar una categoria
    public Category create(CategoryDto dto) {

        String name = dto.name().trim();

        validateUniqueName(name, null);

        Category category = new Category();

        category.setName(name);
        category.setDescription(
    dto.description() == null
        ? ""
        : dto.description().trim()
);
        category.setActive(dto.active());

        return saveCategory(category);
    }

    // Actualizar una categoria
    public Category update(String id, CategoryDto dto) {

        Category category = findById(id);

        String name = dto.name().trim();

        validateUniqueName(name, category.getId());

        category.setName(name);
        category.setDescription(
    dto.description() == null
        ? ""
        : dto.description().trim()
);
        category.setActive(dto.active());

        return saveCategory(category);
    }

    // Activar o desactivar una categoria
    public Category changeStatus(String id, boolean active) {

        Category category = findById(id);

        category.setActive(active);

        return saveCategory(category);
    }

    // Eliminar una categoria
    public void delete(String id) {

        Category category = findById(id);

        if (capRepository.existsByCategoryId(
                category.getId())) {

            throw new ConflictException(
                "No se puede eliminar una categoria "
                + "que tiene gorras asociadas"
            );
        }

        categoryRepository.delete(category);
    }

    // Validar nombres duplicados
    private void validateUniqueName(
            String name,
            ObjectId currentCategoryId) {

        categoryRepository
            .findByNameContainingIgnoreCase(name)
            .stream()
            .filter(category ->
                category.getName().equalsIgnoreCase(name)
            )
            .filter(category ->
                !category.getId().equals(currentCategoryId)
            )
            .findFirst()
            .ifPresent(category -> {

                throw new ConflictException(
                    "Ya existe una categoria con ese nombre"
                );
            });
    }

    // Guardar y controlar duplicados
    private Category saveCategory(Category category) {

        try {

            return categoryRepository.save(category);

        } catch (DuplicateKeyException ex) {

            throw new ConflictException(
                "Ya existe una categoria con ese nombre"
            );
        }
    }

    // Validar identificadores MongoDB
    private ObjectId parseObjectId(String id) {

        if (id == null || !ObjectId.isValid(id)) {

            throw new BadRequestException(
                "El identificador de la categoria no es valido"
            );
        }

        return new ObjectId(id);
    }
}
