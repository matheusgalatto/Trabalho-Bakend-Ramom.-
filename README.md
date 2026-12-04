# FlashMaster API

API RESTful inspirada no Anki para criar, organizar e revisar flashcards.
Stack: Java 17, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA e SQLite.

## Modelo de dados (diagrama de classes)

- **User** (`idUser`, `nome`, `email`, `senha`): 1 usuário tem 0..* baralhos.
- **Baralho** (`idBaralho`, `titulo`, `descricao`, `categoria`, `dataCriacao`, `idUser` FK): 1 baralho tem 0..* cartas.
- **Carta** (`idCarta`, `pergunta`, `resposta`, `dataCriacaoCarta`, `dataRevisao`, `idBaralho` FK, `dificuldade`).
  `dataRevisao` é a data em que a carta deve ser revisada.
- **Dificuldade** (enum): 1 = muitoFacil, 2 = facil, 3 = medio, 4 = dificil, 5 = muitoDificil.

Na API a dificuldade é enviada e recebida como o número de 1 a 5.

## Data de revisão

A `dataRevisao` é calculada pela dificuldade: quanto maior a dificuldade, menor o intervalo até a próxima revisão.

| Dificuldade | Valor | Próxima revisão |
|---|---|---|
| muitoFacil | 1 | em 15 dias |
| facil | 2 | em 7 dias |
| medio | 3 | em 4 dias |
| dificil | 4 | em 2 dias |
| muitoDificil | 5 | em 1 dia |

A data é definida ao criar a carta e recalculada ao registrar uma revisão (`POST /cartas/{id}/revisar`)
ou ao mudar a dificuldade pelo `PUT /cartas/{id}`.

## Como rodar

```bash
export JWT_SECRET="uma-chave-com-pelo-menos-32-caracteres-aqui"   # recomendado
mvn spring-boot:run
```

A API sobe em `http://localhost:8080` e cria o arquivo `flashmaster.db` (SQLite) na pasta do projeto.

## Autenticação (JWT)

Senhas são guardadas apenas como hash BCrypt. A senha nunca é devolvida nas respostas nem escrita em log.

**1. Cadastrar (devolve o token)**

```bash
curl -X POST http://localhost:8080/auth/register -H "Content-Type: application/json" \
  -d '{"nome":"Ana","email":"ana@teste.com","senha":"123456"}'
```

**2. Login (devolve o token)**

```bash
curl -X POST http://localhost:8080/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ana@teste.com","senha":"123456"}'
# {"token":"eyJhbGciOi...","tipo":"Bearer"}
```

**3. Usar o token** em todas as outras rotas, no cabeçalho `Authorization`:

```bash
curl http://localhost:8080/baralhos -H "Authorization: Bearer SEU_TOKEN"
```

O token expira em 120 minutos (`jwt.expiration-minutes`).

## Regras de acesso

| Situação | Resposta |
|---|---|
| Sem token ou token inválido/expirado | `401` |
| Baralho ou carta de outro usuário | `403` |
| Baralho ou carta que não existe | `404` |

O dono de um baralho é sempre o usuário do token; o corpo da requisição não define o dono.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/auth/register` | Cadastra e devolve o token (201) |
| POST | `/auth/login` | Login e devolve o token (200) |
| GET | `/baralhos?categoria=&page=&size=&sort=` | Lista paginada dos meus baralhos |
| POST | `/baralhos` | Cria baralho (201) |
| GET | `/baralhos/{id}` | Busca baralho |
| PUT | `/baralhos/{id}` | Edita baralho |
| DELETE | `/baralhos/{id}` | Exclui baralho e suas cartas (204) |
| GET | `/baralhos/{id}/cartas?dificuldade=&paraRevisar=&page=&size=` | Lista paginada das cartas, ordenada por `dataRevisao`. `paraRevisar=true` traz só as vencidas |
| POST | `/cartas` | Cria carta (201), exige `idBaralho` |
| GET | `/cartas/{id}` | Busca carta |
| PUT | `/cartas/{id}` | Edita carta |
| POST | `/cartas/{id}/revisar` | Registra a revisão (`{"dificuldade": 1..5}`) e recalcula `dataRevisao` |
| DELETE | `/cartas/{id}` | Exclui carta (204) |

Se você já rodou a versão anterior, apague o arquivo `flashmaster.db` antes de subir (a coluna de data da carta mudou).

Exemplo de carta:

```json
{ "idBaralho": 1, "pergunta": "O que é JWT?", "resposta": "JSON Web Token", "dificuldade": 3 }
```

## Evidências (200/201, 401 e 403)

Com a API rodando, execute `./evidencias.sh`. Ele cadastra dois usuários, cria baralho e carta com a Ana
e mostra o `401` sem credencial e o `403` quando o Bruno tenta acessar o baralho da Ana.
