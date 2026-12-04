# Migrations (Flyway)

- Nome: `V<número>__<descricao>.sql` (dois underlines), ex.: `V2__create_cliente.sql`.
- Uma migration por funcionalidade, criada na mesma branch da entidade.
- **Nunca edite uma migration já commitada.** Para mudar o schema, crie uma nova.
- O Hibernate só valida (`ddl-auto: validate`): quem cria e altera tabelas é o Flyway.
