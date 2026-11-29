package com.api.mecanica.usuario;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Cria o primeiro administrador quando não existe nenhum ADMIN ativo.
 * Roda uma única vez: nas próximas inicializações o admin já existe.
 */
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties props;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.existsByPerfilAndAtivoTrue(Perfil.ADMIN)) {
            return;
        }
        if (!StringUtils.hasText(props.email()) || !StringUtils.hasText(props.senha())) {
            log.warn("Nenhum administrador cadastrado e api.admin.email/api.admin.senha não definidos. "
                    + "Defina ADMIN_EMAIL e ADMIN_PASSWORD para criar o admin inicial.");
            return;
        }
        String email = props.email().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCase(email)) {
            log.warn("Já existe um usuário com o e-mail {}, admin inicial não foi criado.", email);
            return;
        }
        String nome = StringUtils.hasText(props.nome()) ? props.nome() : "Administrador";
        repository.save(new Usuario(nome, email, passwordEncoder.encode(props.senha()), Perfil.ADMIN));
        log.info("Administrador inicial criado: {}", email);
    }
}
