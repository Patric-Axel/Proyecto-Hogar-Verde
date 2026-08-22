package com.proyecto.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.proyecto.model.DetallePedido;

@Repository
public interface IDetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {
    @Query("select d from DetallePedido d where d.id_pedido = :pedidoId")
    List<DetallePedido> findByPedidoId(@Param("pedidoId") Integer pedidoId);
}
