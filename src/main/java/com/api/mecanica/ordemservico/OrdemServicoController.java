package com.api.mecanica.ordemservico;

import com.api.mecanica.ordemservico.dto.AbrirOsRequest;
import com.api.mecanica.ordemservico.dto.AlterarStatusRequest;
import com.api.mecanica.ordemservico.dto.CancelarOsRequest;
import com.api.mecanica.ordemservico.dto.DiagnosticoRequest;
import com.api.mecanica.ordemservico.dto.OrdemServicoResponse;
import com.api.mecanica.ordemservico.dto.OrdemServicoResumoResponse;
import com.api.mecanica.security.Permissoes;
import com.api.mecanica.shared.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Ordens de serviço")
@RestController
@RequestMapping("/ordens-servico")
@RequiredArgsConstructor
public class OrdemServicoController {

    private final OrdemServicoService service;

    @Operation(summary = "Abre a OS (check-in de uma ou mais unidades, ou de uma composição inteira)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping
    public ResponseEntity<OrdemServicoResponse> abrir(@RequestBody @Valid AbrirOsRequest req) {
        OrdemServicoResponse criada = service.abrir(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @Operation(summary = "Lista OS com filtros opcionais e combináveis (status pode repetir: ?status=A&status=B)")
    @GetMapping
    public PageResponse<OrdemServicoResumoResponse> listar(
            @RequestParam(required = false) List<StatusOS> status,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) String placa,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate abertaDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate abertaAte,
            @PageableDefault(size = 20, sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable pageable) {
        var filtro = new OrdemServicoSpecs.OrdemServicoFiltro(status, clienteId, placa, abertaDe, abertaAte);
        return service.listar(filtro, pageable);
    }

    @GetMapping("/{id}")
    public OrdemServicoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @Operation(summary = "Registra o diagnóstico (a OS passa para EM_DIAGNOSTICO)")
    @PreAuthorize(Permissoes.OFICINA)
    @PatchMapping("/{id}/diagnostico")
    public OrdemServicoResponse diagnostico(@PathVariable Long id, @RequestBody @Valid DiagnosticoRequest req) {
        return service.registrarDiagnostico(id, req.diagnostico());
    }

    @Operation(summary = "Transições manuais: EM_DIAGNOSTICO, EM_EXECUCAO ou AGUARDANDO_PECA")
    @PreAuthorize(Permissoes.OFICINA)
    @PatchMapping("/{id}/status")
    public OrdemServicoResponse alterarStatus(@PathVariable Long id, @RequestBody @Valid AlterarStatusRequest req) {
        return service.alterarStatus(id, req.status());
    }

    @Operation(summary = "Conclui a OS (exige serviços concluídos e peças aplicadas)")
    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping("/{id}/concluir")
    public OrdemServicoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    @Operation(summary = "Registra a entrega do veículo (OS paga)")
    @PreAuthorize(Permissoes.ATENDIMENTO)
    @PostMapping("/{id}/entregar")
    public OrdemServicoResponse entregar(@PathVariable Long id) {
        return service.entregar(id);
    }

    @Operation(summary = "Cancela a OS (antes do faturamento); peças aplicadas voltam ao estoque")
    @PreAuthorize(Permissoes.GESTAO)
    @PostMapping("/{id}/cancelar")
    public OrdemServicoResponse cancelar(@PathVariable Long id, @RequestBody @Valid CancelarOsRequest req) {
        return service.cancelar(id, req.motivo());
    }
}
