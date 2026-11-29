package com.api.mecanica.integracao.viacep;

import com.api.mecanica.cliente.dto.EnderecoDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Consultas externas")
@RestController
@RequestMapping("/enderecos")
@RequiredArgsConstructor
public class EnderecoController {

    private final ViaCepClient viaCepClient;

    @Operation(summary = "Busca endereço pelo CEP (ViaCEP)")
    @GetMapping("/cep/{cep}")
    public EnderecoDto buscarPorCep(@PathVariable String cep) {
        return viaCepClient.buscarPorCep(cep);
    }
}
