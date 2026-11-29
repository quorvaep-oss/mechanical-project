package com.api.mecanica.cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCpfCnpj(String cpfCnpj);

    boolean existsByCpfCnpjAndIdNot(String cpfCnpj, Long id);

    Page<Cliente> findByNomeContainingIgnoreCaseOrCpfCnpjContaining(String nome, String cpfCnpj,
                                                                     Pageable pageable);
}
