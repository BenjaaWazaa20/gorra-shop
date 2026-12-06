
package com.gorrashop.gorra_shop.service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.bson.types.ObjectId;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.gorrashop.gorra_shop.dto.UserDto;

import com.gorrashop.gorra_shop.exception.BadRequestException;
import com.gorrashop.gorra_shop.exception.ConflictException;
import com.gorrashop.gorra_shop.exception.ResourceNotFoundException;

import com.gorrashop.gorra_shop.model.User;

import com.gorrashop.gorra_shop.repository.UserRepository;
import com.gorrashop.gorra_shop.repository.OrderRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    // Inyeccion de dependencias
    public UserService(
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    // Consultar todos los clientes
    public List<User> findAll() {

        return userRepository.findAll();
    }

    // Consultar cliente por ID
    public User findById(String id) {

        ObjectId objectId = parseObjectId(id);

        return userRepository.findById(objectId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Cliente no encontrado: " + id
                )
            );
    }

    // Registrar un cliente
    public User create(UserDto dto) {

        String email = normalizeEmail(dto.email());

        validateUniqueEmail(email, null);

        User user = new User();

        user.setName(dto.name().trim());
        user.setEmail(email);
        user.setPhone(dto.phone());
        user.setAddress(dto.address().trim());
        user.setCreatedAt(Instant.now());

        return saveUser(user);
    }

    // Actualizar un cliente
    public User update(String id, UserDto dto) {

        User user = findById(id);

        String email = normalizeEmail(dto.email());

        validateUniqueEmail(email, user.getId());

        user.setName(dto.name().trim());
        user.setEmail(email);
        user.setPhone(dto.phone());
        user.setAddress(dto.address().trim());

        return saveUser(user);
    }

    // Eliminar un cliente
    public void delete(String id) {

        User user = findById(id);

        if (!orderRepository.findByUserId(
                user.getId()).isEmpty()) {

            throw new ConflictException(
                "No se puede eliminar un cliente "
                + "que tiene pedidos registrados"
            );
        }

        userRepository.delete(user);
    }

    // Validar que el correo no este duplicado
    private void validateUniqueEmail(
            String email,
            ObjectId currentUserId) {

        userRepository.findByEmail(email)
            .ifPresent(existingUser -> {

                if (!existingUser.getId()
                        .equals(currentUserId)) {

                    throw new ConflictException(
                        "El correo electronico ya esta registrado"
                    );
                }
            });
    }

    // Guardar y controlar errores de duplicidad
    private User saveUser(User user) {

        try {

            return userRepository.save(user);

        } catch (DuplicateKeyException ex) {

            throw new ConflictException(
                "El correo electronico ya esta registrado"
            );
        }
    }

    // Normalizar correo electronico
    private String normalizeEmail(String email) {

        return email.trim()
            .toLowerCase(Locale.ROOT);
    }

    // Validar y convertir identificadores
    private ObjectId parseObjectId(String id) {

        if (id == null || !ObjectId.isValid(id)) {

            throw new BadRequestException(
                "El identificador del cliente no es valido"
            );
        }

        return new ObjectId(id);
    }
}
