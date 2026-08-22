package com.proyecto.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.proyecto.model.Producto;

import jakarta.persistence.LockModeType;

@Repository
public interface IProductoRepository extends JpaRepository<Producto, Integer>,
        JpaSpecificationExecutor<Producto> {
    @Query(value = "SELECT * FROM producto LIMIT 6", nativeQuery = true)
    List<Producto> listarTop6();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id_producto = :id")
    java.util.Optional<Producto> findByIdForUpdate(@Param("id") Integer id);
}
