
package turboplus.turboplus.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import turboplus.turboplus.model.Veiculo;
import turboplus.turboplus.repository.VeiculoRepository;
import turboplus.turboplus.repository.ClienteRepository;
import turboplus.turboplus.repository.AgendamentoRepository;

@Controller
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;

    public VeiculoController(
            VeiculoRepository veiculoRepository,
            ClienteRepository clienteRepository,
            AgendamentoRepository agendamentoRepository) {

        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    // ==============================
    // CADASTRAR VEÍCULO
    // ==============================

    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("veiculo", new Veiculo());
        model.addAttribute("clientes", clienteRepository.findAll());

        return "admin/veiculo-form";
    }

    // ==============================
    // SALVAR VEÍCULO
    // ==============================

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Veiculo veiculo,
            @RequestParam Long clienteId) {

        var cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente não encontrado"));

        veiculo.setCliente(cliente);

        veiculoRepository.save(veiculo);

        return "redirect:/veiculos/listar";
    }

    // ==============================
    // LISTAR TODOS OS VEÍCULOS
    // ==============================

    @GetMapping("/listar")
    public String listar(Model model) {

        var veiculos = veiculoRepository.findAll();

        Map<Long, Long> atendimentosPorVeiculo = new HashMap<>();
        Map<Long, BigDecimal> gastosPorVeiculo = new HashMap<>();
        Map<Long, LocalDateTime> ultimoAtendimentoPorVeiculo = new HashMap<>();

        long totalAtendimentosVeiculos = 0;

        for (Veiculo veiculo : veiculos) {

            Long id = veiculo.getId();

            // Total de atendimentos concluídos
            long totalAtendimentos =
                    agendamentoRepository.countByVeiculoIdAndStatusIgnoreCase(
                            id,
                            "CONCLUIDO"
                    );

            // Total gasto com o veículo
            BigDecimal totalGasto =
                    agendamentoRepository.calcularTotalGastoPorVeiculo(id);

            if (totalGasto == null) {
                totalGasto = BigDecimal.ZERO;
            }

            // Último atendimento concluído
            var ultimoAgendamento =
                    agendamentoRepository
                            .findTopByVeiculoIdAndStatusIgnoreCaseAndDataConclusaoIsNotNullOrderByDataConclusaoDesc(
                                    id,
                                    "CONCLUIDO"
                            );

            atendimentosPorVeiculo.put(id, totalAtendimentos);
            gastosPorVeiculo.put(id, totalGasto);

            totalAtendimentosVeiculos += totalAtendimentos;

            ultimoAgendamento.ifPresent(agendamento ->
                    ultimoAtendimentoPorVeiculo.put(
                            id,
                            agendamento.getDataConclusao()
                    )
            );
        }

        // Dados enviados para o HTML
        model.addAttribute("paginaAtual", "veiculos");
        model.addAttribute("veiculos", veiculos);

        model.addAttribute("totalVeiculos", veiculos.size());

        model.addAttribute(
                "totalAtendimentosVeiculos",
                totalAtendimentosVeiculos
        );

        model.addAttribute(
                "atendimentosPorVeiculo",
                atendimentosPorVeiculo
        );

        model.addAttribute(
                "gastosPorVeiculo",
                gastosPorVeiculo
        );

        model.addAttribute(
                "ultimoAtendimentoPorVeiculo",
                ultimoAtendimentoPorVeiculo
        );

        return "admin/veiculos";
    }
}
