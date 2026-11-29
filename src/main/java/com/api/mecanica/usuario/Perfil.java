package com.api.mecanica.usuario;

public enum Perfil {
    ADMIN,
    CHEFE_OFICINA,
    RECEPCAO,
    MECANICO;

    /** Nome da authority usada pelo Spring Security (ex.: ROLE_ADMIN). */
    public String authority() {
        return "ROLE_" + name();
    }
}
