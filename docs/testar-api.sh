#!/bin/sh
# Executa os 10 testes obrigatórios contra a API em http://localhost:8080
# Uso: ./docs/testar-api.sh | tee docs/evidencias-testes.txt
B=http://localhost:8080/livros
H='Content-Type: application/json'

echo "== Teste 1: GET /livros"; curl -s -i $B; echo
echo "== Teste 2: POST /livros"
curl -s -i -X POST $B -H "$H" -d '{"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}'; echo
echo "== Teste 3: GET /livros"; curl -s $B; echo
echo "== Teste 4: PUT /livros/2"
curl -s -i -X PUT $B/2 -H "$H" -d '{"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"}'; echo
echo "== Teste 5: GET /livros"; curl -s $B; echo
echo "== Teste 6: DELETE /livros/3"; curl -s -i -X DELETE $B/3; echo
echo "== Teste 7: GET /livros"; curl -s $B; echo
echo "== Teste 8: PUT /livros/9999"
curl -s -i -X PUT $B/9999 -H "$H" -d '{"titulo":"X","autor":"Y","ano":2000,"genero":"Z"}'; echo
echo "== Teste 9: DELETE /livros/9999"; curl -s -i -X DELETE $B/9999; echo
echo "== Teste 10: POST /livros sem campo obrigatório"
curl -s -i -X POST $B -H "$H" -d '{"titulo":"Sem autor","ano":2000,"genero":"Fantasia"}'; echo
