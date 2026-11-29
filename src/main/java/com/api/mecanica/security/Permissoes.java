package com.api.mecanica.security;

/**
 * Expressões de autorização usadas em @PreAuthorize.
 *
 * <pre>
 * | Recurso                     | ADMIN | CHEFE_OFICINA | RECEPCAO | MECANICO        |
 * |-----------------------------|-------|---------------|----------|-----------------|
 * | Usuários                    |  sim  | só listar     |   não    | não             |
 * | Clientes / Veículos         |  sim  | sim           |   sim    | leitura         |
 * | Catálogo / Peças / Estoque  |  sim  | sim           | leitura  | leitura         |
 * | Abrir OS / Orçamento        |  sim  | sim           |   sim    | não             |
 * | Atribuir mecânico/cancelar  |  sim  | sim           |   não    | não             |
 * | Executar itens da OS        |  sim  | sim           |   não    | só os seus      |
 * | Pagamentos                  |  sim  | sim           |   sim    | não             |
 * | Relatórios                  |  sim  | sim           |   não    | não             |
 * </pre>
 */
public final class Permissoes {

    public static final String ADMIN = "hasRole('ADMIN')";
    public static final String GESTAO = "hasAnyRole('ADMIN','CHEFE_OFICINA')";
    public static final String ATENDIMENTO = "hasAnyRole('ADMIN','CHEFE_OFICINA','RECEPCAO')";
    public static final String OFICINA = "hasAnyRole('ADMIN','CHEFE_OFICINA','MECANICO')";
    public static final String AUTENTICADO = "isAuthenticated()";

    private Permissoes() {
    }
}
