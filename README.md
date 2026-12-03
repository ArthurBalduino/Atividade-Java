# ViaLivre Locadora 🚗

Projeto acadêmico de um sistema de locadora de veículos desenvolvido em Java, com programação orientada a objetos, herança, polimorfismo, persistência em MySQL via JDBC e interface de linha de comando (CLI).

## Objetivo

Gerenciar o catálogo e a disponibilidade de carros e motos de uma locadora. O sistema permite cadastrar, listar e buscar veículos, simular valores de locação e registrar a retirada e devolução. O escopo não inclui clientes, pagamentos, contratos ou histórico de locações.

## Funcionalidades

- Cadastro de carros (placa, modelo, ano, diária, portas e câmbio).
- Cadastro de motos (placa, modelo, ano, diária, cilindradas e partida elétrica).
- Listagem de todos os veículos cadastrados no banco, com atributos específicos e disponibilidade.
- Busca por placa, modelo, tipo, câmbio ou cilindradas, ignorando maiúsculas/minúsculas.
- Simulação do valor de uma locação: diária × quantidade de dias.
- Registro de locação e devolução, atualizando a disponibilidade no banco.
- Validação de entradas e impedimento de placas duplicadas.

## Diagrama de classes — versão final

![Diagrama de classes UML completo](docs/diagrama-classes.png)

[Versão vetorial (SVG)](docs/diagrama-classes.svg) · [Código PlantUML](docs/diagrama-classes.puml) · [Código Graphviz](docs/diagrama-classes.dot)

### Estrutura orientada a objetos

| Classe       | Responsabilidade                                                                        |
| ------------ | --------------------------------------------------------------------------------------- |
| `Veiculo`    | Classe abstrata que define os atributos comuns e operações de busca e cálculo de valor. |
| `Carro`      | Subclasse de `Veiculo`, com portas e câmbio.                                            |
| `Moto`       | Subclasse de `Veiculo`, com cilindradas e partida elétrica.                             |
| `Cambio`     | Enumeração dos tipos de câmbio.                                                         |
| `Locadora`   | Regras de negócio e integração com a camada de persistência.                            |
| `VeiculoDAO` | Cadastro, leitura e atualização de veículos no banco via JDBC.                          |
| `Conexao`    | Configuração e abertura das conexões.                                                   |
| `Menu`       | Interface CLI, leitura dos dados e apresentação dos resultados.                         |
| `Main`       | Ponto de entrada e montagem das dependências.                                           |

**Herança e polimorfismo:** `Carro` e `Moto` estendem `Veiculo` e sobrescrevem `buscar()`, `getTipo()` e `toString()`. A listagem usa `List<Veiculo>`, preservando os comportamentos e atributos de cada subclasse.

**Encapsulamento:** atributos privados e finais, acesso por getters e validação nos construtores. A disponibilidade é atualizada pelo DAO no banco; novas consultas retornam o estado atualizado.

## Banco de dados

O script de criação está em [`database/schema.sql`](database/schema.sql). É utilizada a estratégia _single-table inheritance_: a tabela `veiculo` armazena os campos comuns e específicos das subclasses, diferenciadas pela coluna `tipo` (`CARRO` ou `MOTO`). Restrições `CHECK` garantem que os campos específicos sejam coerentes com o tipo; a placa é a chave primária. O DAO usa `PreparedStatement` e reconstrói a subclasse adequada nas consultas.

## Tecnologias

Java 21 (compatível com JDK 25, usando release 21), Maven, MySQL 8.4, JDBC e Docker Compose (opcional).

## Como executar

### 1. Inicie o MySQL

O banco `locadora` e a tabela são criados na primeira inicialização do volume. A porta 3306 deve estar livre. Se já houver MySQL local, use a alternativa abaixo.

**Alternativa sem Docker:** execute o arquivo `database/schema.sql` no MySQL Workbench com um usuário administrativo. Em seguida, crie um usuário de desenvolvimento (ou utilize o seu próprio usuário configurando as variáveis de ambiente):

```sql
CREATE USER IF NOT EXISTS 'locadora'@'localhost' IDENTIFIED BY 'locadora_dev';
GRANT SELECT, INSERT, UPDATE ON locadora.* TO 'locadora'@'localhost';
```

### 2. Execute o Java

Com JDK 21 ou superior e Maven instalados:

```bash
mvn compile exec:java
```

No IntelliJ IDEA, abra a pasta como projeto Maven, selecione o JDK 21 ou superior, aguarde a importação das dependências e execute o método `main` de `br.com.locadora.Main`.

### 3. Configuração do banco

| Variável de ambiente | Padrão local                           |
| -------------------- | -------------------------------------- |
| `DB_URL`             | `jdbc:mysql://localhost:3306/locadora` |
| `DB_USER`            | `locadora`                             |
| `DB_PASSWORD`        | `locadora_dev`                         |

Os valores são de desenvolvimento. Não use essas senhas em produção. Se usar o banco do Compose, não é preciso definir variáveis. Para outro banco, configure-as no terminal ou na configuração de execução do IntelliJ.

### 4. Menu do sistema

```text
=== ViaLivre Locadora ===
1 - Cadastrar carro
2 - Cadastrar moto
3 - Listar veículos
4 - Buscar veículo
5 - Simular locação
6 - Locar veículo
7 - Devolver veículo
0 - Sair
```

Exemplo de cadastro: opção `1`, placa `ABC1D23`, modelo `Fiat Argo`, ano `2023`, diária `120.00`, portas `4`, câmbio `MANUAL`. Para a moto, opção `2`, placa `DEF4G56`, modelo `Honda CG 160`, ano `2024`, diária `75`, cilindradas `160`, partida elétrica `S`. Use `3` para listar e `4` para buscar `160`.

O arquivo `database/seed.sql` contém esses mesmos exemplos caso prefira inseri-los diretamente (use apenas uma das formas para evitar placas duplicadas).
# Atividade-Java
