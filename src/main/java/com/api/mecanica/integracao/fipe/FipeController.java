package com.api.mecanica.integracao.fipe;

import com.api.mecanica.integracao.fipe.dto.FipeItem;
import com.api.mecanica.integracao.fipe.dto.FipeValor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Consultas externas")
@RestController
@RequestMapping("/fipe")
@RequiredArgsConstructor
public class FipeController {

    private final FipeClient fipeClient;

    @Operation(summary = "Marcas de caminhões na Tabela FIPE")
    @GetMapping("/marcas")
    public List<FipeItem> marcas() {
        return fipeClient.marcas();
    }

    @GetMapping("/marcas/{marca}/modelos")
    public List<FipeItem> modelos(@PathVariable String marca) {
        return fipeClient.modelos(marca);
    }

    @GetMapping("/marcas/{marca}/modelos/{modelo}/anos")
    public List<FipeItem> anos(@PathVariable String marca, @PathVariable String modelo) {
        return fipeClient.anos(marca, modelo);
    }

    @Operation(summary = "Valor e código FIPE de um modelo/ano (use o código no cadastro do veículo)")
    @GetMapping("/marcas/{marca}/modelos/{modelo}/anos/{ano}")
    public FipeValor valor(@PathVariable String marca, @PathVariable String modelo, @PathVariable String ano) {
        return fipeClient.valor(marca, modelo, ano);
    }
}
