
package turboplus.turboplus.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import turboplus.turboplus.model.Cliente;
import turboplus.turboplus.model.Veiculo;
import turboplus.turboplus.repository.ClienteRepository;
import turboplus.turboplus.repository.VeiculoRepository;
import turboplus.turboplus.repository.AgendamentoRepository;

@Controller
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;
    private final AgendamentoRepository agendamentoRepository;

    public ClienteController(
            ClienteRepository clienteRepository,
            VeiculoRepository veiculoRepository,
            AgendamentoRepository agendamentoRepository) {

        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    // CADASTRAR CLIENTE
    @GetMapping({
            "/clientes/novo",
            "/admin/clientes/novo"
    })
    public String novo(Model model) {

        model.addAttribute("cliente", new Cliente());

        return "admin/cliente-form";
    }

    // SALVAR CLIENTE
    @PostMapping({
            "/clientes/salvar",
            "/admin/clientes/salvar"
    })
    public String salvar(@ModelAttribute Cliente cliente) {

        clienteRepository.save(cliente);

        return "redirect:/admin/clientes/listar";
    }

    // LISTAR CLIENTES
    @GetMapping({
            "/clientes",
            "/clientes/listar",
            "/admin/clientes",
            "/admin/clientes/listar"
    })
    public String listar(Model model) {

        List<Cliente> clientes = clienteRepository.findAll();

        Map<Long, List<Veiculo>> veiculosPorCliente = new HashMap<>();

        for (Cliente cliente : clientes) {

            veiculosPorCliente.put(
                    cliente.getId(),
                    veiculoRepository.findByClienteId(cliente.getId())
            );
        }

        model.addAttribute("clientes", clientes);
        model.addAttribute("veiculosPorCliente", veiculosPorCliente);
        model.addAttribute("totalClientes", clientes.size());
        model.addAttribute("paginaAtual", "clientes");

        return "admin/clientes";
    }

    // DETALHES DO CLIENTE E HISTÓRICO FINANCEIRO
    @GetMapping("/admin/clientes/{id}/detalhes")
    public String detalhes(
            @PathVariable Long id,
            Model model) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente não encontrado"));

        List<Veiculo> veiculos =
                veiculoRepository.findByClienteId(id);

        // Total gasto pelo cliente em todos os veículos
        BigDecimal totalGasto = agendamentoRepository
                .calcularTotalGastoCliente(id);

        if (totalGasto == null) {
            totalGasto = BigDecimal.ZERO;
        }

        // Total gasto individualmente em cada veículo
        Map<Long, BigDecimal> totaisPorVeiculo = new HashMap<>();

        for (Veiculo veiculo : veiculos) {

            BigDecimal totalVeiculo = agendamentoRepository
                    .calcularTotalGastoPorVeiculo(
                            id,
                            veiculo.getId()
                    );

            if (totalVeiculo == null) {
                totalVeiculo = BigDecimal.ZERO;
            }

            totaisPorVeiculo.put(
                    veiculo.getId(),
                    totalVeiculo
            );
        }

        model.addAttribute("cliente", cliente);
        model.addAttribute("veiculos", veiculos);
        model.addAttribute("novoVeiculo", new Veiculo());

        model.addAttribute("totalGasto", totalGasto);
        model.addAttribute("totaisPorVeiculo", totaisPorVeiculo);

        model.addAttribute("paginaAtual", "clientes");

        return "admin/cliente-detalhes";
    }

    // ATUALIZAR DADOS DO CLIENTE
    @PostMapping("/admin/clientes/{id}/atualizar")
    public String atualizarCliente(
            @PathVariable Long id,
            @RequestParam String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String telefone,
            @RequestParam(required = false) String cpf) {

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente não encontrado"));

        cliente.setNome(nome);
        cliente.setEmail(email);
        cliente.setTelefone(telefone);
        cliente.setCpf(cpf);

        clienteRepository.save(cliente);

        return "redirect:/admin/clientes/" + id + "/detalhes";
    }

    // CADASTRAR VEÍCULO PARA O CLIENTE
    @PostMapping("/admin/clientes/{clienteId}/veiculos/salvar")
    public String salvarVeiculo(
            @PathVariable Long clienteId,
            @ModelAttribute("novoVeiculo") Veiculo veiculo) {

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Cliente não encontrado"));

        veiculo.setId(null);
        veiculo.setCliente(cliente);

        veiculoRepository.save(veiculo);

        return "redirect:/admin/clientes/" + clienteId + "/detalhes";
    }

    // ATUALIZAR VEÍCULO
    @PostMapping("/admin/clientes/{clienteId}/veiculos/{veiculoId}/atualizar")
    public String atualizarVeiculo(
            @PathVariable Long clienteId,
            @PathVariable Long veiculoId,
            @RequestParam String marca,
            @RequestParam String modelo,
            @RequestParam String placa,
            @RequestParam(required = false) Integer ano) {

        Veiculo veiculo = veiculoRepository.findById(veiculoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Veículo não encontrado"));

        if (veiculo.getCliente() == null ||
                !veiculo.getCliente().getId().equals(clienteId)) {

            throw new IllegalArgumentException(
                    "Este veículo não pertence a este cliente");
        }

        veiculo.setMarca(marca);
        veiculo.setModelo(modelo);
        veiculo.setPlaca(placa);
        veiculo.setAno(ano);

        veiculoRepository.save(veiculo);

        return "redirect:/admin/clientes/" + clienteId + "/detalhes";
    }

    // EXCLUIR VEÍCULO
    @PostMapping("/admin/clientes/{clienteId}/veiculos/{veiculoId}/excluir")
    public String excluirVeiculo(
            @PathVariable Long clienteId,
            @PathVariable Long veiculoId) {

        Veiculo veiculo = veiculoRepository.findById(veiculoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Veículo não encontrado"));

        if (veiculo.getCliente() == null ||
                !veiculo.getCliente().getId().equals(clienteId)) {

            throw new IllegalArgumentException(
                    "Este veículo não pertence a este cliente");
        }

        veiculoRepository.delete(veiculo);

        return "redirect:/admin/clientes/" + clienteId + "/detalhes";
    }

    // EXCLUIR CLIENTE
    @PostMapping({
            "/clientes/excluir/{id}",
            "/admin/clientes/excluir/{id}"
    })
    public String excluir(@PathVariable Long id) {

        clienteRepository.deleteById(id);

        return "redirect:/admin/clientes/listar";
    }
}
