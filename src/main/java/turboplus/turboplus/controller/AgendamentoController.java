
package turboplus.turboplus.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import turboplus.turboplus.model.Agendamento;
import turboplus.turboplus.repository.AgendamentoRepository;
import turboplus.turboplus.repository.ClienteRepository;
import turboplus.turboplus.repository.VeiculoRepository;

@Controller
@RequestMapping({"/agendamentos", "/admin/agendamentos"})
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;

    private static final Set<String> STATUS_PERMITIDOS = Set.of(
            "PENDENTE",
            "CONFIRMADO",
            "EM_ANDAMENTO",
            "CANCELADO"
    );

    public AgendamentoController(
            AgendamentoRepository agendamentoRepository,
            ClienteRepository clienteRepository,
            VeiculoRepository veiculoRepository) {

        this.agendamentoRepository = agendamentoRepository;
        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
    }

    // ==========================================
    // NOVO AGENDAMENTO
    // ==========================================

    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("agendamento", new Agendamento());
        model.addAttribute("clientes", clienteRepository.findAll());
        model.addAttribute("veiculos", veiculoRepository.findAll());

        return "admin/agendamento-form";
    }

    // ==========================================
    // SALVAR AGENDAMENTO
    // ==========================================

    @PostMapping("/salvar")
    @Transactional
    public String salvar(
            @RequestParam Long clienteId,
            @RequestParam Long veiculoId,
            @RequestParam String servico,
            @RequestParam String dataHora,
            RedirectAttributes redirectAttributes) {

        try {

            if (clienteId == null || veiculoId == null) {
                throw new IllegalArgumentException(
                        "Selecione um cliente e um veículo.");
            }

            if (servico == null || servico.isBlank()) {
                throw new IllegalArgumentException(
                        "Informe o serviço do agendamento.");
            }

            var cliente = clienteRepository.findById(clienteId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Cliente não encontrado."));

            var veiculo = veiculoRepository.findById(veiculoId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Veículo não encontrado."));

            if (veiculo.getCliente() == null ||
                    !veiculo.getCliente().getId().equals(clienteId)) {

                throw new IllegalArgumentException(
                        "O veículo selecionado não pertence ao cliente informado.");
            }

            LocalDateTime dataAgendamento;

            try {
                dataAgendamento = LocalDateTime.parse(dataHora);
            } catch (DateTimeParseException | NullPointerException e) {
                throw new IllegalArgumentException(
                        "Informe uma data e um horário válidos.");
            }

            Agendamento agendamento = new Agendamento();

            agendamento.setCliente(cliente);
            agendamento.setVeiculo(veiculo);
            agendamento.setServico(servico.trim());
            agendamento.setDataHora(dataAgendamento);
            agendamento.setStatus("PENDENTE");

            agendamentoRepository.save(agendamento);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Agendamento cadastrado com sucesso!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/admin/agendamentos/listar";
    }

    // ==========================================
    // LISTAR AGENDAMENTOS
    // ==========================================

    @GetMapping("/listar")
    public String listar(Model model) {

        var agendamentos = agendamentoRepository.findAll();

        long totalAgendamentos = agendamentos.size();

        long pendentes = agendamentos.stream()
                .filter(a -> "PENDENTE".equalsIgnoreCase(a.getStatus()))
                .count();

        long emAndamento = agendamentos.stream()
                .filter(a -> "EM_ANDAMENTO".equalsIgnoreCase(a.getStatus()))
                .count();

        long concluidos = agendamentos.stream()
                .filter(a -> "CONCLUIDO".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("agendamentos", agendamentos);
        model.addAttribute("totalAgendamentos", totalAgendamentos);
        model.addAttribute("pendentes", pendentes);
        model.addAttribute("emAndamento", emAndamento);
        model.addAttribute("concluidos", concluidos);

        return "admin/agendamentos";
    }

    // ==========================================
    // ATUALIZAR STATUS
    // ==========================================

    @PostMapping("/status/{id}")
    @Transactional
    public String atualizarStatus(
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {

            Agendamento agendamento = agendamentoRepository.findById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Agendamento não encontrado."));

            String statusAtual = agendamento.getStatus();

            if ("CONCLUIDO".equalsIgnoreCase(statusAtual)) {
                throw new IllegalArgumentException(
                        "Um serviço concluído não pode ter seu status alterado.");
            }

            if ("CANCELADO".equalsIgnoreCase(statusAtual)) {
                throw new IllegalArgumentException(
                        "Um agendamento cancelado não pode ser alterado.");
            }

            if (status == null || status.isBlank()) {
                throw new IllegalArgumentException(
                        "Selecione um status válido.");
            }

            String novoStatus = status.trim().toUpperCase(Locale.ROOT);

            if (!STATUS_PERMITIDOS.contains(novoStatus)) {
                throw new IllegalArgumentException(
                        "Status informado não é permitido.");
            }

            agendamento.setStatus(novoStatus);

            agendamentoRepository.save(agendamento);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Status do agendamento atualizado!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/admin/agendamentos/listar";
    }

    // ==========================================
    // FINALIZAR SERVIÇO
    // ==========================================

    @PostMapping("/finalizar/{id}")
    @Transactional
    public String finalizar(
            @PathVariable Long id,
            @RequestParam BigDecimal valorTotal,
            @RequestParam(required = false) String observacoes,
            @RequestParam(required = false) String comentario,
            RedirectAttributes redirectAttributes) {

        try {

            Agendamento agendamento = agendamentoRepository.findById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Agendamento não encontrado."));

            String statusAtual = agendamento.getStatus();

            if ("CONCLUIDO".equalsIgnoreCase(statusAtual)) {
                throw new IllegalArgumentException(
                        "Este serviço já foi concluído.");
            }

            if ("CANCELADO".equalsIgnoreCase(statusAtual)) {
                throw new IllegalArgumentException(
                        "Não é possível finalizar um serviço cancelado.");
            }

            if (valorTotal == null ||
                    valorTotal.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Informe um valor maior que zero para o serviço.");
            }

            if (valorTotal.scale() > 2) {
                throw new IllegalArgumentException(
                        "O valor deve ter no máximo duas casas decimais.");
            }

            if (observacoes != null && observacoes.length() > 2000) {
                throw new IllegalArgumentException(
                        "As observações podem ter no máximo 2000 caracteres.");
            }

            if (comentario != null && comentario.length() > 2000) {
                throw new IllegalArgumentException(
                        "O comentário pode ter no máximo 2000 caracteres.");
            }

            // Dados financeiros
            agendamento.setValorTotal(valorTotal);

            // Informações do atendimento
            agendamento.setObservacoes(
                    observacoes == null ? null : observacoes.trim()
            );

            agendamento.setComentario(
                    comentario == null ? null : comentario.trim()
            );

            // Conclusão automática
            agendamento.setDataConclusao(LocalDateTime.now());
            agendamento.setStatus("CONCLUIDO");

            agendamentoRepository.save(agendamento);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    "Serviço finalizado com sucesso! O valor foi registrado no histórico financeiro."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/admin/agendamentos/listar";
    }
}
