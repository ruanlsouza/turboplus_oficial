
package turboplus.turboplus.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import turboplus.turboplus.model.Agendamento;

public interface AgendamentoRepository
        extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByClienteId(Long clienteId);

    List<Agendamento> findTop5ByOrderByDataHoraDesc();

    long countByStatusIgnoreCase(String status);

    // Total gasto pelo cliente em todos os veículos
    @Query("""
        SELECT COALESCE(SUM(a.valorTotal), 0)
        FROM Agendamento a
        WHERE a.cliente.id = :clienteId
        AND UPPER(a.status) = 'CONCLUIDO'
        AND a.valorTotal IS NOT NULL
    """)
    BigDecimal calcularTotalGastoCliente(
            @Param("clienteId") Long clienteId
    );

    // Total gasto em um veículo específico de um cliente
    @Query("""
        SELECT COALESCE(SUM(a.valorTotal), 0)
        FROM Agendamento a
        WHERE a.cliente.id = :clienteId
        AND a.veiculo.id = :veiculoId
        AND UPPER(a.status) = 'CONCLUIDO'
        AND a.valorTotal IS NOT NULL
    """)
    BigDecimal calcularTotalGastoPorVeiculo(
            @Param("clienteId") Long clienteId,
            @Param("veiculoId") Long veiculoId
    );

    // Quantidade de atendimentos concluídos do cliente
    long countByClienteIdAndStatusIgnoreCase(
            Long clienteId,
            String status
    );

    // Agendamentos em execução
    List<Agendamento> findByStatusIgnoreCaseOrderByDataHoraAsc(
            String status
    );

    // Faturamento total dos serviços concluídos
    @Query("""
        SELECT COALESCE(SUM(a.valorTotal), 0)
        FROM Agendamento a
        WHERE UPPER(a.status) = 'CONCLUIDO'
        AND a.valorTotal IS NOT NULL
    """)
    BigDecimal calcularFaturamentoTotal();

    // Quantidade de atendimentos concluídos por veículo
    long countByVeiculoIdAndStatusIgnoreCase(
            Long veiculoId,
            String status
    );

    // Valor total gasto em um veículo
    @Query("""
        SELECT COALESCE(SUM(a.valorTotal), 0)
        FROM Agendamento a
        WHERE a.veiculo.id = :veiculoId
        AND UPPER(a.status) = 'CONCLUIDO'
        AND a.valorTotal IS NOT NULL
    """)
    BigDecimal calcularTotalGastoPorVeiculo(
            @Param("veiculoId") Long veiculoId
    );

    // Último atendimento concluído do veículo
    Optional<Agendamento> findTopByVeiculoIdAndStatusIgnoreCaseAndDataConclusaoIsNotNullOrderByDataConclusaoDesc(
            Long veiculoId,
            String status
    );
}
