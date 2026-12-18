# Publicação do Prumo em dois repositórios GitHub

Nomes planejados:
- prumo-api — Java / Spring Boot / API REST.
- prumo-web — React / TypeScript / Vite.

Preserve o repositório original e seus commits. As novas bases serão exportadas de uma revisão local versionada, e não copiadas diretamente da pasta de trabalho. Isso evita transferir o banco local, dependências, configurações ignoradas e o histórico antigo para os novos repositórios. Cada novo repositório terá um commit inicial limpo e um README que aponta para a origem/histórico preservado. Se um histórico separado de cada componente for indispensável, outra opção é filtrar o histórico com git subtree e auditá-lo antes de publicar; não é necessária para o portfólio.

## 1. Instalar os documentos no projeto atual

Extraia este ZIP na raiz de C:\projetos\taskflow-design-patterns-java. Ele contém apenas documentação e regras de ignore. Não altera código, configurações da API ou banco.

Confira branch e arquivos:

```powershell
cd C:\projetos\taskflow-design-patterns-java
git status --short
git add backend frontend FULLSTACK.md PUBLICACAO-PRUMO.md
git --no-pager diff --cached --name-only
git ls-files -- "backend/data/*" "*.mv.db" "*.db" "*.sqlite*" ".env" "*/.env" ".env.*" "*/.env.*"
git --no-pager grep --cached -I -l -i -E "password|secret|token|api.?key|jdbc:|PRIVATE KEY"
```

Revise possíveis ocorrências localmente (nomes de arquivos não comprovam ausência de segredos). Não publique senhas, tokens, dados do H2, chaves, nomes de servidores corporativos ou informações internas. Verifique também o endereço de e-mail configurado para os commits, respeitando sua preferência de privacidade.

Depois de aprovar a revisão:

```powershell
git commit -m "feat: implement authentication and launch Prumo identity and docs"
git push -u origin feature/authentication
git status
```

## 2. Criar dois repositórios remotos

Abra https://github.com/new e crie prumo-api e prumo-web na sua conta. Comece privado se desejar revisar tudo antes de torná-los públicos. Não selecione inicialização com README, license ou .gitignore, pois os arquivos locais já estão prontos. A escolha posterior de uma licença deve ser uma decisão consciente do autor.

## 3. Exportar somente o conteúdo rastreado

Confirme que está na branch feature/authentication, com o commit correto e a árvore limpa. Para cada componente, use um destino novo. O comando abaixo não copia arquivos ignorados ou o diretório .git.

```powershell
cd C:\projetos\taskflow-design-patterns-java
git status
git log -1 --oneline
$destApi = "C:\projetos\prumo-api"
$destWeb = "C:\projetos\prumo-web"
if ((Test-Path $destApi) -or (Test-Path $destWeb)) { throw "Pasta de destino já existe. Pare e confira antes de sobrescrever." }
$export = Join-Path $env:TEMP ("prumo-export-" + (Get-Date -Format "yyyyMMdd-HHmmss"))
New-Item -ItemType Directory -Path $export -ErrorAction Stop | Out-Null
$archive = Join-Path $export "prumo-code.zip"
git archive --format=zip --output="$archive" HEAD backend frontend
if ($LASTEXITCODE -ne 0) { throw "Exportação falhou." }
Expand-Archive -LiteralPath $archive -DestinationPath $export -ErrorAction Stop
Move-Item -LiteralPath (Join-Path $export "backend") -Destination $destApi -ErrorAction Stop
Move-Item -LiteralPath (Join-Path $export "frontend") -Destination $destWeb -ErrorAction Stop
```

## 4. Versionar a API

```powershell
cd C:\projetos\prumo-api
git init -b main
git add .
git --no-pager diff --cached --name-only
git ls-files -- "data/*" "*.mv.db" "*.db" "*.sqlite*" ".env" ".env.*" "*.pem" "*.key"
git --no-pager grep --cached -I -l -i -E "password|secret|token|api.?key|jdbc:|PRIVATE KEY"
```

Revise os arquivos antes de prosseguir:

```powershell
git commit -m "feat: initialize Prumo REST API"
git remote add origin https://github.com/Caiodev4real/prumo-api.git
git push -u origin main
```

## 5. Versionar o frontend

```powershell
cd C:\projetos\prumo-web
git init -b main
git add .
git --no-pager diff --cached --name-only
git ls-files -- "node_modules/*" "dist/*" ".env" ".env.*" "*.pem" "*.key"
git --no-pager grep --cached -I -l -i -E "password|secret|token|api.?key|jdbc:|PRIVATE KEY"
```

Revise os arquivos antes de prosseguir:

```powershell
git commit -m "feat: initialize Prumo React web client"
git remote add origin https://github.com/Caiodev4real/prumo-web.git
git push -u origin main
```

## 6. Executar a aplicação em pastas independentes

Terminal 1:
```powershell
cd C:\projetos\prumo-api
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Terminal 2:
```powershell
cd C:\projetos\prumo-web
npm.cmd ci
npm.cmd run dev
```

A aplicação terá um banco H2 novo na raiz da API. Seus dados anteriores permanecem no repositório local original e no backup. Não copie o banco para o GitHub. Pare instâncias anteriores antes de usar as mesmas portas.

## 7. Descrição e tópicos sugeridos

prumo-api:
API REST de produtividade com Java 21, Spring Boot, JWT, BCrypt e persistência JPA.
Tópicos: java, spring-boot, rest-api, spring-security, jwt, jpa, maven.

prumo-web:
Interface de produtividade com React e TypeScript: dashboard, Kanban, calendário e autenticação.
Tópicos: react, typescript, vite, tailwindcss, kanban, productivity, frontend.

Ajuste as URLs nos README.md se escolher nomes distintos. O projeto atual é uma aplicação de estudo local, com funcionalidades verificadas, mas sem deploy público nem integração de IA pronta.
