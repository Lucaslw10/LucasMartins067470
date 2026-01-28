Resumo rápido do que fizemos

1) Problema inicial
- No PowerShell o comando `curl` é um alias para o cmdlet `Invoke-WebRequest`, que não aceita os mesmos argumentos do `curl.exe` e pode pedir o parâmetro `Uri` interativamente.

2) O que eu fiz
- Criei o script `setup-curl-alias.ps1` na raiz do projeto que:
  - faz backup do seu profile PowerShell,
  - adiciona uma função `curl` (ou cria/força um alias) que chama `curl.exe`,
  - aplica a mudança na sessão atual.
- Executei o script com você e verifiquei que `curl -s http://localhost:8080/actuator/health` retorna o JSON com `status: UP`.

3) Como testar (na sua máquina)
- Abra uma nova janela do PowerShell e rode:

```powershell
Get-Command -Name curl -All
curl -s http://localhost:8080/actuator/health
```

- Resultado esperado: uma linha mostrando `Alias -> curl.exe` ou `Function curl`, e o JSON de health.

4) Como reverter (restaurar o profile anterior)
- Se quiser desfazer tudo e voltar ao profile anterior:

```powershell
Copy-Item -Path "$PROFILE.bak" -Destination $PROFILE -Force
. $PROFILE
```

5) Arquivos criados/alterados
- `setup-curl-alias.ps1` (na raiz) — script usado para aplicar mudanças.
- `$PROFILE` (seu profile) — foi modificado, e um backup foi salvo em `$PROFILE.bak`.
- `CURL-ALIAS-README.md` — este arquivo.

6) Próximos passos que eu recomendo
- Abra uma nova janela do PowerShell e rode os comandos de teste (passo 3) para confirmar persistência.
- Se preferir, eu posso reverter agora com os comandos do passo 4 (você precisa rodá-los ou me autorizar a gerar um script que você execute).

Se quiser, eu gero um `README.md` formal no root (substituindo este), ou eu executo a restauração (eu não posso executar comandos no seu PC; eu gero os comandos e você cola no terminal).