package org.example.agencia.repository;

import org.example.agencia.model.Cliente;
import org.example.agencia.model.StatusCliente;
import org.example.agencia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByStatusCliente(StatusCliente statusCliente);
    long countByResponsavel(User user);
    long countByResponsavelAndStatusCliente(User user, StatusCliente statusCliente);

    @Query("SELECT COALESCE(SUM(c.valorOrcamento), 0) FROM Cliente c " +
            "WHERE c.statusCliente = :status AND c.dataFechamento BETWEEN :inicio AND :fim")
    BigDecimal somarFaturamento(StatusCliente status, LocalDate inicio, LocalDate fim);

    long countByStatusClienteAndDataFechamentoBetween(StatusCliente status, LocalDate inicio, LocalDate fim);
}
