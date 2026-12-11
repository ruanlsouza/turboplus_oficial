
package turboplus.turboplus.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import turboplus.turboplus.enums.Servico;
import turboplus.turboplus.repository.ClienteRepository;
import turboplus.turboplus.repository.AgendamentoRepository;
import turboplus.turboplus.repository.VeiculoRepository;

@Controller
public class AdminController {

    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final VeiculoRepository veiculoRepository;

    public AdminController(
            ClienteRepository clienteRepository,
            AgendamentoRepository agendamentoRepository,
            VeiculoRepository veiculoRepository) {

        this.clienteRepository = clienteRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @GetMapping({"/admin/", "/admin", "/admin/login"})
    public String login() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String validarLogin(
            @RequestParam String usuario,
            @RequestParam String senha,
            Model model) {

        if (usuario.equals("admin@turboplus.com.br")
                && senha.equals("123456")) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("erro", "Usuário ou senha incorretos!");
        return "admin/login";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        // CLIENTES E VEÍCULOS
        model.addAttribute(
                "totalClientes",
                clienteRepository.count()
        );

        model.addAttribute(
                "totalVeiculos",
                veiculoRepository.count()
        );

        // SERVIÇOS CADASTRADOS
        model.addAttribute(
                "totalServicos",
                Servico.values().length
        );

        // AGENDAMENTOS
        model.addAttribute(
                "totalAgendamentos",
                agendamentoRepository.count()
        );

        model.addAttribute(
                "totalPendentes",
                agendamentoRepository.countByStatusIgnoreCase("PENDENTE")
        );

        model.addAttribute(
                "totalEmAndamento",
                agendamentoRepository.countByStatusIgnoreCase("EM_ANDAMENTO")
        );

        model.addAttribute(
                "totalConcluidos",
                agendamentoRepository.countByStatusIgnoreCase("CONCLUIDO")
        );

        // FATURAMENTO: SOMENTE SERVIÇOS CONCLUÍDOS
        BigDecimal faturamento = agendamentoRepository.calcularFaturamentoTotal();

        if (faturamento == null) {
            faturamento = BigDecimal.ZERO;
        }

        model.addAttribute("faturamentoTotal", faturamento);

        // AGENDAMENTOS RECENTES
        model.addAttribute(
                "agendamentosRecentes",
                agendamentoRepository.findTop5ByOrderByDataHoraDesc()
        );

        // SERVIÇOS EM EXECUÇÃO
        model.addAttribute(
                "agendamentosEmExecucao",
                agendamentoRepository.findByStatusIgnoreCaseOrderByDataHoraAsc("EM_ANDAMENTO")
        );

        return "admin/dashboard";
    }
}
