#!/usr/bin/env bash
# Testa toda a API. Uso: bash testar.sh   (a API precisa estar rodando em localhost:8080)
BASE=${BASE:-http://localhost:8080}
H='Content-Type: application/json'
OK=0; FALHA=0; BODY=""

# check "descrição" CODIGO_ESPERADO <argumentos do curl>
check() {
  local desc=$1 esperado=$2; shift 2
  local out code
  out=$(curl -s -w $'\n%{http_code}' "$@")
  code=${out##*$'\n'}
  BODY=${out%$'\n'*}
  if [ "$code" = "$esperado" ]; then
    echo "OK      [$code] $desc"; OK=$((OK+1))
  else
    echo "FALHOU  [$code, esperado $esperado] $desc"; echo "        resposta: $BODY"; FALHA=$((FALHA+1))
  fi
}
campo() { echo "$BODY" | sed -E "s/.*\"$1\":\"?([^\",}]+)\"?.*/\1/"; }

EMAIL_A="ana$RANDOM@teste.com"; EMAIL_B="bruno$RANDOM@teste.com"

echo "=== AUTENTICAÇÃO ==="
check "cadastro da Ana" 201 -X POST $BASE/auth/register -H "$H" -d "{\"nome\":\"Ana\",\"email\":\"$EMAIL_A\",\"senha\":\"123456\"}"
TA=$(campo token)
check "cadastro do Bruno" 201 -X POST $BASE/auth/register -H "$H" -d "{\"nome\":\"Bruno\",\"email\":\"$EMAIL_B\",\"senha\":\"123456\"}"
TB=$(campo token)
check "login da Ana" 200 -X POST $BASE/auth/login -H "$H" -d "{\"email\":\"$EMAIL_A\",\"senha\":\"123456\"}"
check "resposta do login não contém senha" 200 -X POST $BASE/auth/login -H "$H" -d "{\"email\":\"$EMAIL_A\",\"senha\":\"123456\"}"
echo "$BODY" | grep -qi "senha\|123456" && { echo "FALHOU  resposta expõe senha"; FALHA=$((FALHA+1)); } || echo "OK      resposta sem senha"
check "login com senha errada" 401 -X POST $BASE/auth/login -H "$H" -d "{\"email\":\"$EMAIL_A\",\"senha\":\"errada\"}"
check "e-mail repetido" 409 -X POST $BASE/auth/register -H "$H" -d "{\"nome\":\"Ana\",\"email\":\"$EMAIL_A\",\"senha\":\"123456\"}"
check "senha curta" 400 -X POST $BASE/auth/register -H "$H" -d '{"nome":"X","email":"x@teste.com","senha":"123"}'

echo; echo "=== SEM CREDENCIAL ==="
check "GET /baralhos sem token" 401 $BASE/baralhos
check "GET /baralhos com token inválido" 401 $BASE/baralhos -H "Authorization: Bearer token.invalido.aqui"
check "POST /cartas sem token" 401 -X POST $BASE/cartas -H "$H" -d '{}'

echo; echo "=== BARALHOS (Ana) ==="
check "cria baralho Java" 201 -X POST $BASE/baralhos -H "$H" -H "Authorization: Bearer $TA" -d '{"titulo":"Java","descricao":"Spring Boot","categoria":"Programacao"}'
ID=$(campo idBaralho)
check "cria baralho Historia" 201 -X POST $BASE/baralhos -H "$H" -H "Authorization: Bearer $TA" -d '{"titulo":"Historia","descricao":"Brasil","categoria":"Humanas"}'
check "lista paginada" 200 "$BASE/baralhos?page=0&size=10" -H "Authorization: Bearer $TA"
check "filtro por categoria" 200 "$BASE/baralhos?categoria=Programacao" -H "Authorization: Bearer $TA"
echo "$BODY" | grep -q "Historia" && { echo "FALHOU  filtro trouxe baralho de outra categoria"; FALHA=$((FALHA+1)); } || echo "OK      filtro só trouxe a categoria pedida"
check "busca por id" 200 $BASE/baralhos/$ID -H "Authorization: Bearer $TA"
check "edita baralho" 200 -X PUT $BASE/baralhos/$ID -H "$H" -H "Authorization: Bearer $TA" -d '{"titulo":"Java Avancado","descricao":"Spring Boot","categoria":"Programacao"}'
check "baralho inexistente" 404 $BASE/baralhos/999999 -H "Authorization: Bearer $TA"
check "título em branco" 400 -X POST $BASE/baralhos -H "$H" -H "Authorization: Bearer $TA" -d '{"titulo":""}'

echo; echo "=== CARTAS E DATA DE REVISÃO (Ana) ==="
check "cria carta dificuldade 3" 201 -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TA" -d "{\"idBaralho\":$ID,\"pergunta\":\"O que e JWT?\",\"resposta\":\"JSON Web Token\",\"dificuldade\":3}"
CID=$(campo idCarta); REV3=$(campo dataRevisao)
check "cria carta dificuldade 5" 201 -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TA" -d "{\"idBaralho\":$ID,\"pergunta\":\"O que e BCrypt?\",\"resposta\":\"Hash de senha\",\"dificuldade\":5}"
REV5=$(campo dataRevisao)
echo "        dataRevisao dificuldade 3: $REV3"
echo "        dataRevisao dificuldade 5: $REV5"
[[ "$REV5" < "$REV3" ]] && echo "OK      dificuldade maior = revisão mais cedo" || { echo "FALHOU  dificuldade 5 deveria revisar antes da 3"; FALHA=$((FALHA+1)); }
check "lista cartas do baralho" 200 $BASE/baralhos/$ID/cartas -H "Authorization: Bearer $TA"
check "busca carta por id" 200 $BASE/cartas/$CID -H "Authorization: Bearer $TA"
check "revisa carta (achou facil = 2)" 200 -X POST $BASE/cartas/$CID/revisar -H "$H" -H "Authorization: Bearer $TA" -d '{"dificuldade":2}'
echo "        nova dataRevisao: $(campo dataRevisao)"
check "edita carta" 200 -X PUT $BASE/cartas/$CID -H "$H" -H "Authorization: Bearer $TA" -d '{"pergunta":"O que e JWT?","resposta":"JSON Web Token (RFC 7519)","dificuldade":2}'
check "cartas para revisar hoje (nenhuma vencida)" 200 "$BASE/baralhos/$ID/cartas?paraRevisar=true" -H "Authorization: Bearer $TA"
check "filtro por dificuldade" 200 "$BASE/baralhos/$ID/cartas?dificuldade=5" -H "Authorization: Bearer $TA"
check "dificuldade inválida (9)" 400 -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TA" -d "{\"idBaralho\":$ID,\"pergunta\":\"a\",\"resposta\":\"b\",\"dificuldade\":9}"
check "carta sem idBaralho" 400 -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TA" -d '{"pergunta":"a","resposta":"b","dificuldade":1}'

echo; echo "=== ISOLAMENTO ENTRE USUÁRIOS (Bruno tentando acessar dados da Ana) ==="
check "Bruno lista os baralhos dele (200, sem os da Ana)" 200 $BASE/baralhos -H "Authorization: Bearer $TB"
echo "$BODY" | grep -q "Java" && { echo "FALHOU  Bruno enxerga baralho da Ana"; FALHA=$((FALHA+1)); } || echo "OK      lista do Bruno não contém baralhos da Ana"
check "Bruno lê baralho da Ana" 403 $BASE/baralhos/$ID -H "Authorization: Bearer $TB"
check "Bruno edita baralho da Ana" 403 -X PUT $BASE/baralhos/$ID -H "$H" -H "Authorization: Bearer $TB" -d '{"titulo":"hack"}'
check "Bruno exclui baralho da Ana" 403 -X DELETE $BASE/baralhos/$ID -H "Authorization: Bearer $TB"
check "Bruno lista cartas do baralho da Ana" 403 $BASE/baralhos/$ID/cartas -H "Authorization: Bearer $TB"
check "Bruno cria carta no baralho da Ana" 403 -X POST $BASE/cartas -H "$H" -H "Authorization: Bearer $TB" -d "{\"idBaralho\":$ID,\"pergunta\":\"x\",\"resposta\":\"y\",\"dificuldade\":1}"
check "Bruno lê carta da Ana" 403 $BASE/cartas/$CID -H "Authorization: Bearer $TB"
check "Bruno revisa carta da Ana" 403 -X POST $BASE/cartas/$CID/revisar -H "$H" -H "Authorization: Bearer $TB" -d '{"dificuldade":1}'
check "Bruno edita carta da Ana" 403 -X PUT $BASE/cartas/$CID -H "$H" -H "Authorization: Bearer $TB" -d '{"pergunta":"x","resposta":"y","dificuldade":1}'
check "Bruno exclui carta da Ana" 403 -X DELETE $BASE/cartas/$CID -H "Authorization: Bearer $TB"

echo; echo "=== EXCLUSÃO (Ana) ==="
check "Ana exclui a carta" 204 -X DELETE $BASE/cartas/$CID -H "Authorization: Bearer $TA"
check "carta excluída não existe mais" 404 $BASE/cartas/$CID -H "Authorization: Bearer $TA"
check "Ana exclui o baralho" 204 -X DELETE $BASE/baralhos/$ID -H "Authorization: Bearer $TA"
check "baralho excluído não existe mais" 404 $BASE/baralhos/$ID -H "Authorization: Bearer $TA"

echo; echo "======================================"
echo "Resultado: $OK OK, $FALHA falharam"
[ $FALHA -eq 0 ] && echo "Tudo certo." || echo "Cole aqui as linhas FALHOU e o erro do terminal da API."
