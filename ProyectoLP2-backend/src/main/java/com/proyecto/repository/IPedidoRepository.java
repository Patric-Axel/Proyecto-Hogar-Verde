package com.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.proyecto.model.Pedido;

@Repository
public interface IPedidoRepository extends JpaRepository<Pedido, Integer> {
    @Query("select p from Pedido p where p.id_usuario = :usuarioId order by p.id_pedido desc")
    List<Pedido> findByUsuarioId(@Param("usuarioId") Integer usuarioId);
}
