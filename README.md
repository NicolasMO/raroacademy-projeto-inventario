
# 🖥️ Projeto Final - Controle de Inventário Raro Academy

## 💡 Sobre o Projeto

O projeto **Equipamentos Raros** tem como objetivo o controle de inventário da empresa Raro Academy, garantindo o envio e a devolução correta de equipamentos como notebooks, monitores e celulares para colaboradores contratados ou desligados.

Este sistema realiza:
- Cadastro e autenticação de usuários com confirmação por e-mail
- Recuperação de senha com tokens temporários
- Controle de estoque mínimo e alertas automáticos
- Cadastro e movimentação de equipamentos
- Registro de colaboradores e seus endereços
- Integração com serviços externos como ViaCEP e envio de e-mails

---

## 🚀 Tecnologias Utilizadas

- Java 21
- Spring Boot 3.5.3
- Spring Security
- Spring Data JPA
- PostgreSQL
- Flyway (com suporte a PostgreSQL)
- Lombok
- JWT (jjwt-api, impl, jackson)
- OpenFeign (para integração com ViaCEP)
- Swagger (⚠deve ser incluído: springdoc-openapi)
- Spring Validation (Bean Validation API)
- Spring Web (para criação da API REST)
- Postman (ferramenta de testes)
- Jacoco (para cobertura de testes)
- JUnit 5 (junit-jupiter)
- Mockito (mockito-core)
- RestAssured (spring-mock-mvc)

---

## 📦 Como Executar o Projeto

### Com Maven:
```bash
./mvnw spring-boot:run
```
## 🔐 Autenticação

Autenticação baseada em JWT, com tokens enviados no header Authorization`.

### 🔸 Login

```http
POST /autenticacao/login
```

Request:
```json
{ "email": "email@exemplo.com", "senha": "SenhaForte123" }
```
![img.png](img.png)
### 🔸 Logout
```http
POST /autenticacao/logout
```

---

## 👤 Funcionalidade de Usuário

> O módulo de **Usuário** permite o controle seguro de autenticação e gerenciamento de contas na plataforma.
- O cadastro é realizado via Postman ou Swagger com a aplicação rodando, com os campos: nome, email e senha. A senha deve conter no mínimo 8 caracteres, com pelo menos uma letra maiúscula e um número. Após o cadastro, a senha é criptografada antes de ser armazenada no banco de dados.
- Um e-mail de confirmação é enviado com um token único e válido por 2 horas. Ao clicar no link ou utilizar o token manualmente (caso deseje copiar direto do banco), o usuário ativa a conta e passa a ter acesso completo à API.
- Caso necessário o usuário consegue reenviar o token. 
- O login é feito com e-mail e senha. Se válido, um JWT Token é gerado e deve ser utilizado nas requisições privadas da API. Basta copiá-lo e enviá-lo no header Authorization como Bearer {token}.
- Para recuperar senha, o usuário informa o e-mail e recebe um token por e-mail. Esse token também expira em 2 horas e só pode ser usado uma única vez. Basta enviá-lo junto à nova senha para redefinição.
- Há três tipos de tokens:
- JWT: gerado no login, utilizado para autenticação.
- Token de confirmação de conta: uso único, 2h de validade.
- Token de redefinição de senha: uso único, 2h de validade.
- Tokens expirados, inválidos ou reutilizados são automaticamente rejeitados.
- O logout remove o acesso do token atual. Após isso, qualquer tentativa de acessar a API exigirá um novo login.
- O usuário pode realizar operações de CRUD (criar, consultar, atualizar e deletar) com base no seu ID.

---
## 👤 Funcionalidade de Colaboradores

> O módulo de **Colaboradores** permite o gerenciamento completo do ciclo de vida dos funcionários da empresa, desde a contratação até o desligamento ou eventual reativação.
- O cadastro de um colaborador inclui informações como nome, e-mail, CPF, cargo, telefone, data de admissão e, quando aplicável, a data de desligamento. O sistema também realiza a captura automática de endereço a partir do CEP informado, com a possibilidade de definir o tipo de endereço (residencial, comercial, entre outros) por meio da integração com a API ViaCEP.
- Colaboradores podem ser listados em formato paginado, permitindo a navegação eficiente por grandes volumes de dados. É possível buscar os dados completos de um colaborador específico por seu ID, além de realizar alterações em campos individuais (como e-mail ou telefone) sem a necessidade de atualizar o cadastro inteiro.
- Quando necessário, o cadastro completo do colaborador também pode ser atualizado. Caso o vínculo do colaborador com a empresa chegue ao fim, é possível desativá-lo sem excluir seu registro — garantindo a preservação de seu histórico.
- O sistema oferece ainda a possibilidade de listar todos os colaboradores inativos e reativar aqueles que retornarem à empresa. Além disso, é possível consultar uma lista ordenada com as próximas contratações previstas, permitindo planejamento e alocação de equipamentos de forma proativa.

---

## 👤 Funcionalidade de Equipamentos

> Os módulos de **Equipamentos**, **Tipos de Equipamento** e **Especificações** permitem o controle detalhado do inventário físico da empresa, desde o cadastro técnico até o acompanhamento do estoque e características associadas.
- O sistema permite cadastrar equipamentos com informações como número de série, marca, modelo, status atual e data de aquisição. Cada equipamento é vinculado a um tipo específico (como notebook, monitor, celular, etc.) e pode conter múltiplas especificações técnicas (ex: memória RAM, sistema operacional, armazenamento).
- O sistema permite incluir equipamentos que não vieram de pedidos.
- O módulo de Tipos de Equipamento permite definir e manter categorias de equipamentos, com atributos como nome, tempo médio de configuração e estoque mínimo necessário para manter o atendimento às demandas da empresa. É possível editar totalmente ou parcialmente essas informações, como por exemplo, atualizar apenas o valor do estoque mínimo.
- Já o módulo de Especificações permite manter um catálogo técnico separado com características reutilizáveis entre diferentes equipamentos, como "SSD 1TB", "Linux Ubuntu", "Intel i7", entre outros.
- Todos os dados podem ser listados de forma paginada, consultados individualmente, alterados ou removidos conforme necessidade, garantindo um controle preciso, organizado e flexível sobre os recursos físicos da organização.

---

## 📦 Funcionalidade de Estoque

> O módulo de **Estoque** permite visualizar e monitorar, em tempo real, a situação dos equipamentos disponíveis, alocados ou com qualquer outro status, com base em filtros por tipo e status, garantindo apoio à tomada de decisões e gestão eficiente dos recursos.
- Na visualização geral, é possível consultar a quantidade de equipamentos por tipo, comparando o estoque atual com o estoque mínimo definido para cada categoria. Os filtros tipoEquipamento e status são opcionais e podem ser combinados para gerar relatórios mais precisos, como equipamentos "notebooks" com status "disponível" e "alocado".
- Já a visualização detalhada fornece uma listagem paginada de equipamentos com todas as suas informações: número de série, modelo, marca, especificações técnicas, data de aquisição e status. Neste caso, o filtro por tipoEquipamento é obrigatório, e o filtro por múltiplos status também está disponível.
- Esse módulo é essencial para manter o controle de reposição, detectar faltas no estoque, evitar atrasos nas entregas e emitir alertas quando os níveis de segurança estiverem abaixo do esperado.

---

## 🚨 Funcionalidade de Alerta

> O sistema possui um mecanismo de **alerta** automático que monitora continuamente os níveis de estoque dos tipos de equipamentos cadastrados, garantindo que a operação não seja comprometida por falta de recursos.
- Sempre que a quantidade atual de um determinado tipo de equipamento atinge ou fica abaixo do estoque mínimo definido, um e-mail de alerta é enviado automaticamente para o(s) usuário(s) responsável(is).

Essa notificação informa:
- O tipo de equipamento afetado.
- A quantidade atual disponível no estoque.
- O estoque mínimo configurado para aquele tipo.
- Esse recurso é essencial para antecipar reposições e evitar a indisponibilidade de equipamentos, mantendo a operação eficiente e dentro dos prazos esperados, principalmente para novas contratações e trocas emergenciais.

---

## 📑 Funcionalidade de Pedidos

> O módulo de **Pedidos** permite o controle centralizado de solicitações de novos equipamentos, desde a criação até a confirmação de entrega, oferecendo suporte ao planejamento de aquisições e à gestão de estoque da empresa.
- O sistema permite registrar pedidos contendo um ou mais equipamentos, informando modelo, marca, tipo e especificações técnicas. Apenas tipos e especificações já cadastrados são aceitos. Cada pedido armazena datas importantes como solicitação, previsão de entrega e efetiva entrega, além de status de acompanhamento.
- É possível consultar os pedidos por ID, ou ainda realizar buscas por período de solicitação, previsão de entrega ou status de entrega, com dados paginados. O sistema também fornece contagens automáticas de equipamentos solicitados, entregues e pendentes, úteis para relatórios e análises.
- Ao receber um equipamento solicitado, é possível confirmar sua entrega informando o número de série. O equipamento é então automaticamente cadastrado no inventário da empresa com status de “disponível”.
- Essa funcionalidade é essencial para alinhar compras com as previsões de novas contratações e garantir a disponibilidade adequada de recursos.

---

## 🔄 Funcionalidade de Equipamentos Alocados
> O módulo de **Equipamentos Alocados** permite registrar e acompanhar a movimentação de equipamentos entre a empresa e os colaboradores, garantindo controle sobre o envio, devolução e condições de uso dos itens entregues.
- O sistema registra todas as alocações de equipamentos para colaboradores, incluindo informações como: datas de envio, previsão e realização da entrega, data de devolução (se houver), status atual do equipamento e observações adicionais.
- É possível listar todas as alocações, consultar os equipamentos associados a um colaborador específico dentro de um período, ou gerar relatórios de previsão de devoluções com estatísticas sobre o número de itens entregues, pendentes ou já devolvidos. Todos os resultados são paginados para facilitar o uso em ambientes com grandes volumes de dados.
- Ao final do ciclo, o sistema permite confirmar o recebimento de devoluções, registrando a data de retorno, o novo status do equipamento (como “disponível”, “danificado”, etc.) e observações sobre sua condição no momento da devolução.
- Essa funcionalidade assegura visibilidade completa sobre o ciclo de vida dos equipamentos dentro da organização e ajuda a prevenir perdas, extravios e uso indevido.

---

## 📦 Funcionalidade de Alocação de Equipamentos
> O módulo de **Alocação Equipamentos** gerencia todo o fluxo de envio e devolução de equipamentos entre a Raro e seus colaboradores.
- Após o cadastro de colaboradores e equipamentos, o sistema permite registrar a alocação com datas previstas de envio e devolução. A data de envio pode ser confirmada posteriormente, assim que o equipamento sair da Raro.
- Quando o colaborador recebe o equipamento, o status do item é alterado para “alocado”. No momento que é devolvido pra Raro, o sistema registra a data efetiva e atualiza o status do equipamento (por exemplo, “disponível” ou “danificado”).
- O sistema também disponibiliza relatórios detalhados com o total de equipamentos alocados, pendentes de devolução e já devolvidos, fornecendo uma visão clara e gerencial das operações de alocação.

---

## ⚙️ Módulo de Parâmetros
> O módulo de parâmetros reúne indicadores operacionais essenciais para cada tipo de equipamento, como:
- Tempo médio de envio por região.
- Tempo médio de consumo de estoque.
- Taxa média de defeitos. 
- Tempo médio de reposição.
- Esses dados são constantemente atualizados com base no uso real dos equipamentos, permitindo análises mais precisas e decisões proativas.
- Além disso, todos os parâmetros podem ser configurados e ajustados conforme as necessidades da operação.
- Esse módulo garante previsibilidade, planejamento mais eficiente e reduz riscos de atraso ou falta de equipamentos.

---

## 🧩 Modelo Entidade-Relacionamento (MER)


- `usuario`: id, nome, email, senha
- `tokens:` id, token, data_expiracao, utilizado, tipo, usuario_id (FK)
- `colaborador`: id, nome, email, cpf, telefone, data_admissao, data_demissao
- `endereco_colaborador`: id_colaborador (FK), cep, logradouro, bairro, numero, cidade, estado
- `equipamento`: numero_serie (PK), marca, modelo, data_aquisicao, tempo_uso, status
- `tipo_equipamento`: id, nome, tempo_configuracao
- `especificacoes:` id, descricao, valor
- `parametros`: id, tempo reposição/consumo/envio, taxa defeito, tipo_equipamento
- `tempos_envio_por_regiao`: id, região, tempo_envio_dias, parametro
- `pedido`: id, data solicitação, data entrega, data previsão entrega, status pedido, equipamentos
- `equipamento_pedido`: id, pedido, modelo, marca, tipo_equipamento, especificações, entregue
- `equipamento_pedido_especificacao`: id, descrição, valor, equipamento_pedido
- `equipamento_alocado`: id, numero_serie (FK), colaborador_id (FK), datas de entrega/devolução e previstas de entrega/devolução, devolvido, status equipamento, observação
- `alocação:` id, numero_serie, colaborador_id, datas de envio/entrega/devolução e previstas de entrega/devolução

---

## 👥 Endpoints de Usuário

- `POST /usuarios` – Cadastro com confirmação por e-mail
- `GET /usuarios/confirmar?token=...` – Confirmação de cadastro
- `POST /usuarios/esqueci-senha` – Recuperação de senha
- `POST /usuarios/redefinir-senha` – Redefinir senha
- `POST /usuarios/reenvio-confirmacao` - Reenviar e-mail de confirmação
- `GET /usuarios/{id}` – Buscar usuário por ID
- `PUT /usuarios/{id}` – Atualizar usuário
- `DELETE /usuarios/{id}` – Deletar usuário

---

## 👥 Endpoints de Colaboradores

- `POST /colaborador` – Cadastrar novo colaborador com dados pessoais e endereço via CEP
- `GET /colaborador` – Listar colaboradores ativos (paginado com page e size)
- `GET /colaborador/{id}` – Buscar colaborador por ID
- `PUT /colaborador/{id}` – Atualizar todos os dados de um colaborador
- `PATCH /colaborador/{id}` – Atualizar apenas campos específicos do colaborador
- `DELETE /colaborador/{id}` – Deletar colaborador permanentemente
- `PATCH /colaborador/{id}/desativar` – Marcar colaborador como inativo (sem deletar)
- `PATCH /colaborador/{id}/ativar` – Reativar colaborador anteriormente desativado
- `GET /colaborador/inativos` – Listar colaboradores inativos (paginado)
- `GET /colaborador/novas-contratacoes` – Listar contratações futuras por data (paginado)
- `PUT /alocacoes/equipamentos/{idAlocacao}/confirmacao/colaborador` – Confirma entrega do equipamento para colaborador
- `PUT /alocacoes/equipamentos/{idAlocacao}/devolucao/colaborador` – Confirma devolução do equipamento

---

## 💻 Endpoints de Equipamentos

- `GET /equipamentos?pagina=0&tamanho=10` – Listar todos os equipamentos (paginado)
- `GET /equipamentos/{numeroSerie}` – Buscar equipamento por número de série
- `POST /equipamentos` – Cadastrar novo equipamento com tipo e especificações
- `PUT /equipamentos/{numeroSerie}` – Atualizar dados do equipamento
- `DELETE /equipamentos/{numeroSerie}` – Deletar equipamento do sistema

---

## 💻 Endpoints de Tipos de Equipamentos

- `GET /tipos-equipamentos?pagina=0&tamanho=10` – Listar todos os tipos de equipamentos (paginado)
- `GET /tipos-equipamentos/{id}` – Buscar tipo de equipamento por ID
- `POST /tipos-equipamentos` – Cadastrar novo tipo de equipamento
- `PUT /tipos-equipamentos/{id}` – Atualizar todos os dados de um tipo de equipamento
- `PATCH /tipos-equipamentos/{id}/estoque-minimo` – Atualizar apenas o valor do estoque mínimo
- `DELETE /tipos-equipamentos/{id}` – Deletar tipo de equipamento

---

## 💻 Endpoints de Especificações

- `GET /especificacoes?pagina=0&tamanho=10` – Listar todas as especificações (paginado)
- `GET /especificacoes/{id}` – Buscar especificação por ID
- `POST /especificacoes` – Cadastrar uma nova especificação (descrição e valor)
- `PUT /especificacoes/{id}` – Atualizar os campos da especificação
- `DELETE /especificacoes/{id}` – Deletar uma especificação

---

## 📦 Endpoints de Estoque

- `GET /estoque/geral` – Consultar o estoque geral por tipo de equipamento (filtros opcionais: tipoEquipamento, status)
- `GET /estoque/geral?tipoEquipamento=` – Filtrar por tipo de equipamento
- `GET /estoque/geral?tipoEquipamento=notebook&status=DISPONIVEL&status=` – Filtrar por tipo e múltiplos status
- `GET /estoque/detalhado` – Consultar estoque detalhado por tipo de equipamento
- `GET /estoque/detalhado?tipoEquipamento=` – Detalhar por tipo
- `GET /estoque/detalhado?tipoEquipamento=NOTEBOOK&status=ALOCADO&status=DISPONIVEL&pagina=0&tamanho=10` – Estoque detalhado com múltiplos status e paginação

---

## 📑 Endpoints de Pedidos

- `GET /pedidos/{id}` – Buscar pedido por ID
- `POST /pedidos` – Solicitar equipamentos (um ou mais por pedido)
- `GET /pedidos/periodo?inicio=...&fim=... `– Listar pedidos por data de solicitação (paginado)
- `GET /pedidos/previsao/pendente?inicio=...&fim=...` – Listar pedidos com previsão de entrega no período (pendentes)
- `GET /pedidos/entregues?inicio=...&fim=...` – Listar pedidos entregues no período informado
- `PATCH /pedidos/confirmar-equipamento` – Confirmar entrega de equipamento e cadastrá-lo com número de série

---

## 🔄 Endpoints de Equipamentos Alocados

- `GET /alocacao/equipamentos` – Listar todos os equipamentos alocados (paginado)
- `GET /alocacao/equipamentos/relatorio?inicio=...&fim=...` – Listar equipamentos com devolução prevista por período
- `GET /alocacao/equipamentos/colaborador/{id}?inicio=...&fim=...` – Listar equipamentos alocados por colaborador dentro de um período
- `PUT /alocacao/equipamentos/confirmar-recebimento` - Confirma devolução do equipamento e atualiza seu status 
- `PUT /alocacao/equipamentos/{id}/confirmacao/colaborador` - Confirma o recebimento da alocação pelo colaborador
- `PUT /alocacao/equipamentos/{id}/devolucao/colaborador` - Registra a devolução de um equipamento feita pelo colaborador

---

## 🔄 Endpoints de Alocação 


- `GET /alocacao` – Listar todas as alocações (paginado)
- `GET /alocacao/{id}` – Buscar alocação por ID
- `POST /alocacao` – Cadastrar nova alocação de equipamento
- `PUT /alocacao/{id}/data-envio` – Atualizar data real de envio do equipamento
- `PUT /alocacao/{id}/data-entrega` – Atualizar data real de entrega ao colaborador
- `PUT /alocacao/{id}/data-devolucao` – Atualizar data real de devolução à empresa
- `PUT /alocacao/equipamentos/confirmar-recebimento` – Confirmar devolução de equipamento, incluindo status e observações
- `DELETE /alocacao/{id}` – Deletar alocação por ID


---

## ⚙️ Endpoints de Parâmetros

- `POST /parametros` – Criar novo conjunto de parâmetros para um tipo de equipamento
- `GET /parametros` – Listar todos os parâmetros cadastrados
- `PUT /parametros/{id}` – Atualizar os dados de um parâmetro existente 
- `DELETE /parametros/{id}` – Remover um conjunto de parâmetros pelo ID

---


## 🔗 Integrações Externas

- ViaCEP API – busca automática de endereço por CEP
- Spring Mail – envio de e-mail de confirmação e recuperação de senha

---

## 🧪 Testes

Gera relatório com JaCoCo
```bash
./mvn clean verify
```

Documento inicial para organizar o projeto com as documentações de cada parte.

- Configuração do Docker: [DOCKER](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/blob/develop/CONFIG_DOCKER.md)
- Repository: [REPOSITORY](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/blob/develop/REPOSITORY.md)
- Models: [MODELS](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/model)
- Services: [SERVICES](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/service)
- Controllers: [CONTROLLERS](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/controller)
- Configurations: [CONFIG](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/config)
- Data Transfer Objects: [DTO](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/dto)
- Enums: [ENUM](https://git.raroacademy.com.br/nicolas.oliveira/projeto-final/-/tree/develop/src/main/java/br/com/raroacademy/projetofinal/enums)