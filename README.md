# Trabalho-Bakend-Ramom.-
# FlashMaster API

API RESTful inspirada no método Anki para criação, organização e revisão de flashcards com suporte opcional a imagens e controle de acertos e erros.

## Integrantes
- Matheus Ramos Galatto
- Carlos Zeferino

## Problema
Estudantes sofrem com a curva do esquecimento ao revisar conteúdos de forma desorganizada, gastando tempo em assuntos já dominados em vez de priorizar os pontos de maior dificuldade.

## Domínio e Escopo
O sistema atua na área educacional (EdTech) e gerencia o ciclo de estudo por meio de usuários, baralhos,cartas e registros de revisão:

- Usuários: cadastro, login e vínculo de propriedade sobre os baralhos criados.
- Baralhos: criação, edição, exclusão e listagem paginada por tema ou categoria.
- Cartas: cadastro de pergunta (frente), resposta (verso), URL opcional de imagem, status de aprendizado e data da próxima revisão.
- Revisõe: registro do desempenho do usuário em cada cartão (erro ou níveis de acerto) para atualizar o status e calcular a próxima revisão.
- carta: cadastro de pergunta (frente), resposta (verso), URL opcional de imagem, status de aprendizado e data da próxima revisão.
- Revisões: registro do desempenho do usuário em cada cartão (erro ou níveis de acerto) para atualizar o status e calcular a próxima revisão.
- Consultas: listagem com paginação, filtros (categoria, baralho, status) e ordenação por data de revisão.

## Tecnologias
- Java e Spring Boot
- Sql


# FlashMaster API

API RESTful para gerenciamento de flashcards com repetição espaçada, desenvolvida em Java com Spring Boot. Permite o cadastro de usuários, organização de baralhos por categoria, criação e revisão de cartas, com autenticação stateless via JWT e controle de acesso baseado em propriedade (ownership).

## Tecnologias Utilizadas

- **Java** + **Spring Boot**
- **Spring Data JPA / Hibernate** (ORM e Specifications)
- **Spring Security** + **JJWT 0.12.6** (Autenticação JWT HS256 e BCrypt)
- **Jakarta Bean Validation** (Validação de DTOs)

## Arquitetura do Projeto

```text
├── controller/   # Endpoints REST (Auth, Baralho, Carta)
├── dto/          # Records de entrada e saída com validações
├── exception/    # Exceções de domínio e RestExceptionHandler (RFC 9457)
├── mapper/       # Conversão entre Entidades e DTOs
├── model/        # Entidades JPA (User, Baralho, Carta, Dificuldade)
├── repository/   # Interfaces Spring Data JPA
├── security/     # Filtro JWT, JwtService, UserDetailsService e SecurityConfig
└── service/      # Regras de negócio e validação de propriedade (ownership)

comandos 
iniciar-
$env:JWT_SECRET="chave-super-secreta-flashmaster-2026-minimo-32-caracteres"
.\mvnw.cmd spring-boot:run

Método,Rota,Descrição,Status
POST,/cartas,Cria uma carta em um baralho do usuário,201 Created
GET,/cartas/baralho/{idBaralho},Lista cartas do baralho com paginação,200 OK
GET,/cartas/{id},Busca carta por ID (apenas dono),200 OK
PUT,/cartas/{id},"Atualiza pergunta, resposta, dificuldade ou baralho",200 OK
POST,/cartas/{id}/revisoes,"Registra revisão, atualizando dificuldade e data",200 OK
DELETE,/cartas/{id},Remove carta (apenas dono),204 No Content

-erro 401 nao autorizado 
curl.exe -i http://localhost:8080/baralhos

-201 Cadastro created usuario 
$userA = Invoke-RestMethod -Uri http://localhost:8080/auth/register -Method Post -ContentType "application/json" -Body '{"nome":"user","email":"usuario.a@teste.com","senha":"123456"}'
$tokenA =$userA.accessToken
$userA

Criar Baralho (201) e listar com filtro/paginação
# Criar baralho do Usuário A
$baralho = Invoke-RestMethod -Uri http://localhost:8080/baralhos -Method Post -ContentType "application/json" -Headers @{ Authorization = "Bearer $tokenA" } -Body '{"titulo":"Spring Security","descricao":"Revisao de JWT e filtros","categoria":"Backend"}'
$idBaralho =$baralho.idBaralho
$baralho

# Listar com paginação, ordenação e filtro por categoria (exibindo HTTP 200)
curl.exe -i -H "Authorization: Bearer $tokenA" "http://localhost:8080/baralhos?pagina=0&tamanho=5&categoria=Backend&ordenar=titulo"

# Criar carta vinculada ao baralho
$carta = Invoke-RestMethod -Uri http://localhost:8080/cartas -Method Post -ContentType "application/json" -Headers @{ Authorization = "Bearer $tokenA" } -Body "{`"pergunta`":`"O que significa Stateless?`",`"resposta`":`"O servidor nao guarda sessao; toda requisicao leva o JWT.`",`"dificuldade`":`"MEDIO`",`"idBaralho`":$idBaralho}"
$idCarta =$carta.idCarta
$carta

# Registrar revisão da carta (atualiza dificuldade e dataUltimaRevisao)
'{"dificuldade":"FACIL"}' | curl.exe -i -X POST "http://localhost:8080/cartas/$idCarta/revisoes" -H "Authorization: Bearer $tokenA" -H "Content-Type: application/json" --data-binary "@-"

-erro403 
# Cadastrar Usuário B
$userB = Invoke-RestMethod -Uri http://localhost:8080/auth/register -Method Post -ContentType "application/json" -Body '{"nome":"Outro Aluno","email":"usuario.b@teste.com","senha":"123456"}'
$tokenB =$userB.accessToken

# Usuário B tenta buscar o baralho do Usuário A (deve retornar 403)
curl.exe -i -H "Authorization: Bearer $tokenB" "http://localhost:8080/baralhos/$idBaralho"

# Usuário B tenta deletar o baralho do Usuário A (deve retornar 403)
curl.exe -i -X DELETE -H "Authorization: Bearer $tokenB" "http://localhost:8080/baralhos/$idBaralho"

erro 400- 
'{"titulo":"","descricao":"Sem titulo","categoria":""}' | curl.exe -i -X POST http://localhost:8080/baralhos -H "Authorization: Bearer $tokenA" -H "Content-Type: application/json" --data-binary "@-"
