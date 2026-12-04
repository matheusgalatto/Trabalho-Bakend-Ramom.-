#!/usr/bin/env bash
# Gera as evidências da história: 200/201, 401 e 403. Requer a API rodando em localhost:8080.
BASE=http://localhost:8080
H='Content-Type: application/json'
j() { sed -n 's/.*"'"$1"'":"\{0,1\}\([^",}]*\).*/\1/p'; }

echo "== Cadastro de Ana e Bruno (201)"
TA=$(curl -s -X POST $BASE/auth/register -H "$H" -d '{"nome":"Ana","email":"ana@teste.com","senha":"123456"}' | j token)
TB=$(curl -s -X POST $BASE/auth/register -H "$H" -d '{"nome":"Bruno","email":"bruno@teste.com","senha":"123456"}' | j token)

echo "== Login da Ana (200)"
curl -s -o /dev/null -w "%{http_code}\n" -X POST $BASE/auth/login -H "$H" -d '{"email":"ana@teste.com","senha":"123456"}'

echo "== Ana cria baralho (201)"
RESP=$(curl -s -w "\n%{http_code}" -X POST $BASE/baralhos -H "$H" -H "Authorization: Bearer $TA" \
  -d '{"titulo":"Java","descricao":"Spring Boot","categoria":"Programacao"}')
echo "$RESP" | tail -n1
ID=$(echo "$RESP" | head -n1 | j idBaralho)

echo "== Ana cria carta (201)"
curl -s -o /dev/null -w "%{http_code}\n" -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TA" \
  -d "{\"idBaralho\":$ID,\"pergunta\":\"O que é JWT?\",\"resposta\":\"JSON Web Token\",\"dificuldade\":3}"

echo "== Ana lista os baralhos (200)"
curl -s -o /dev/null -w "%{http_code}\n" $BASE/baralhos -H "Authorization: Bearer $TA"

echo "== Sem credencial (401)"
curl -s -o /dev/null -w "%{http_code}\n" $BASE/baralhos

echo "== Credencial inválida (401)"
curl -s -o /dev/null -w "%{http_code}\n" $BASE/baralhos -H "Authorization: Bearer token.invalido.aqui"

echo "== Bruno tenta ler o baralho da Ana (403)"
curl -s -w "\n%{http_code}\n" $BASE/baralhos/$ID -H "Authorization: Bearer $TB"

echo "== Bruno tenta criar carta no baralho da Ana (403)"
curl -s -o /dev/null -w "%{http_code}\n" -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TB" \
  -d "{\"idBaralho\":$ID,\"pergunta\":\"x\",\"resposta\":\"y\",\"dificuldade\":1}"
