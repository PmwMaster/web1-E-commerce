# Loja Web — E-commerce com PostgreSQL, Filters, Listeners e GitHub Codespaces

**Aluno:** Cristiano Xavier
**Disciplina:** Programação para Web I — CST em Sistemas para Internet — IFTO Campus Palmas (2026/2)
**Atividade:** Prova 4 — Banco de dados, JDBC, JavaBeans, DAO, CRUD e consultas

## Descrição

Continuação do e-commerce das atividades anteriores. A aplicação Java Web (Servlets + JSP/JSTL, Tomcat 9) agora:

- persiste usuários, produtos, pedidos e itens no **PostgreSQL** via **JDBC + DAO** (`ConnectionFactory`, `UsuarioDAO`, `ProdutoDAO`, `PedidoDAO`);
- autentica o login consultando o banco e guarda o usuário na sessão (`usuarioLogado`);
- mantém o carrinho na **HttpSession** (`carrinho`);
- protege recursos com o **`AutenticacaoFilter`** e garante UTF-8 com o **`EncodingFilter`** (ordem definida no `web.xml`);
- usa **Listeners**: `AplicacaoListener` (`inicioAplicacao` + teste de conexão com o banco) e `SessaoListener` (`sessoesAtivas`, com `AtomicInteger` por causa da concorrência);
- fecha pedidos em **uma única transação JDBC** (`commit`/`rollback`), limpando o carrinho somente após sucesso.

## Executar no GitHub Codespaces

1. No repositório, clique em **Code → Codespaces → Create codespace on main**.
   O ambiente (`.devcontainer/`) sobe automaticamente dois containers:
   - `app`: Java 17 + Maven (onde a aplicação é compilada e executada);
   - `db`: PostgreSQL 16, criado e populado pelos scripts de `db/init/`.
2. Quando o Codespace terminar de abrir, execute no terminal:

   ```bash
   bash scripts/run.sh
   ```

   O script compila o projeto (`mvn package`) e inicia um Tomcat 9 na porta **8080** (plugin Cargo).
   Assim que a aplicação responde, ele torna a porta 8080 **pública** e imprime a URL, no formato
   `https://<nome-do-codespace>-8080.app.github.dev/`.
3. Se a porta não ficar pública automaticamente: aba **PORTS** → botão direito na porta **8080** →
   **Port Visibility → Public**. Teste a URL em uma janela anônima.

Para parar a aplicação: `Ctrl + C` no terminal.

### Comandos úteis

```bash
mvn package                             # compilar (gera target/loja-web-sessao.war)
mvn package cargo:run                   # compilar e executar em http://localhost:8080/
psql -h localhost -U postgres -d loja   # senha: postgres
```

A conexão é configurável pelas variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`
(padrão: `jdbc:postgresql://localhost:5432/loja`, `postgres`, `postgres`).

## Credenciais de teste

| Nome | E-mail | Senha | Situação |
|---|---|---|---|
| Cristiano Xavier | `cristiano@email.com` | `123456` | ativo |
| Carlos Lima | `carlos@email.com` | `123456` | ativo |
| Usuário Inativo | `inativo@email.com` | `123456` | inativo (login recusado) |

## Endpoints principais

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| GET | `/` | Página inicial ("Olá, Nome", início da aplicação e sessões ativas no rodapé) | público |
| GET / POST | `/login` | Formulário e autenticação no PostgreSQL | público |
| GET | `/assets/*` | CSS e arquivos estáticos | público |
| GET | `/logout` | Invalida a sessão | público |
| GET | `/produtos` | Lista produtos ativos do banco | protegido |
| GET / DELETE | `/carrinho` | Exibe / limpa o carrinho da sessão | protegido |
| POST / DELETE | `/carrinho/itens?id=N` | Adiciona / remove produto do carrinho | protegido |
| GET | `/checkout` | Revisão do pedido (cliente, itens, subtotal, total) | protegido |
| POST | `/pedidos` | Confirma o pedido (transação JDBC) | protegido |
| GET | `/pedidos` e `/pedidos?id=N` | Meus pedidos / detalhes do pedido | protegido |

Acessar um recurso protegido sem login redireciona para `/login`.

## Como testar o fechamento do pedido

1. Acesse a URL da aplicação e entre com `cristiano@email.com` / `123456`.
2. Em **Produtos**, clique em **Adicionar ao carrinho** em alguns produtos (repita para aumentar a quantidade).
3. Em **Carrinho**, clique em **Finalizar compra** → abre `GET /checkout` com nome, e-mail, itens,
   quantidades, subtotais e total.
4. Clique em **Confirmar pedido** (`POST /pedidos`). A aplicação mostra a confirmação com o número do pedido
   e o carrinho fica vazio.
5. Confira os registros no banco (terminal do Codespace):

   ```bash
   docker exec -it $(docker ps -qf "ancestor=postgres:16") psql -U postgres -d loja \
     -c "SELECT * FROM pedido ORDER BY id DESC" \
     -c "SELECT * FROM pedido_item ORDER BY id DESC"
   ```

   Ou pela extensão de PostgreSQL do VS Code (host `localhost`, usuário/senha `postgres`, banco `loja`),
   ou pela própria aplicação em **Meus pedidos**.

**Erro na gravação:** se qualquer INSERT falhar, o `PedidoDAO` executa `rollback()`, nada é gravado,
o carrinho é preservado e o checkout é exibido novamente com uma mensagem de erro.

## Testes realizados

| # | Teste | Resultado esperado |
|---|---|---|
| 1 | Login com usuário existente | redireciona para `/` com "Olá, Cristiano Xavier" |
| 2 | Login inválido (senha errada ou usuário inativo) | mensagem "E-mail ou senha inválidos." |
| 3 | `/produtos` | 5 produtos ativos vindos do PostgreSQL (o inativo não aparece) |
| 4 | `/produtos`, `/carrinho`, `/carrinho/itens`, `/checkout`, `/pedidos` sem login | `302` → `/login` |
| 5 | Adicionar produtos ao carrinho | itens e quantidades na sessão |
| 6 | `/checkout` | dados do usuário, itens, subtotais e total corretos |
| 7 | Confirmar pedido | registros em `pedido` e `pedido_item` |
| 8 | Após sucesso | carrinho vazio |
| 9 | Logout | sessão invalidada; `/produtos` volta a redirecionar para `/login` |
| 10 | Contador de sessões | aumenta ao criar sessões e diminui no logout/expiração |
| 11 | `/assets/css/style.css` sem login | `200` (não bloqueado pelo Filter) |

## Estrutura

```
.devcontainer/            Codespaces (Java 17 + Maven + PostgreSQL 16)
db/init/                  01-schema.sql (tabelas, FKs) e 02-dados.sql (dados de teste)
scripts/run.sh            compila, executa e publica a porta 8080
src/main/java/br/edu/ifto/web/
  dao/                    ConnectionFactory, UsuarioDAO, ProdutoDAO, PedidoDAO, DAOException
  filter/                 EncodingFilter, AutenticacaoFilter
  listener/               AplicacaoListener, SessaoListener
  model/                  Usuario, Produto, Carrinho, ItemCarrinho, Pedido, PedidoItem
  servlet/                Login, Logout, Produto, Carrinho, CarrinhoItem, Checkout, Pedido
src/main/webapp/
  WEB-INF/web.xml         ordem dos filtros, listeners, locale e encoding
  WEB-INF/views/          JSPs (sem SQL) + fragmentos de cabeçalho/rodapé
  assets/css/style.css    layout das aulas anteriores
```

## Restrições atendidas

- Nenhum SQL nas JSPs — todo acesso ao banco está nos DAOs.
- `Connection` nunca é guardada em `HttpSession` ou `ServletContext` (aberta e fechada em cada operação).
- O controle de acesso é feito somente pelo `AutenticacaoFilter`, não repetido nos Servlets.
- Pedido e itens são gravados em uma única transação.

## Evidências e Capturas de Tela

- **URL pública (GitHub Codespaces):** https://redesigned-space-adventure-4j6vpg67gg57h79r4-8080.app.github.dev/

### 1. Aplicação em execução (/produtos)
![Aplicação em execução](prints/01-aplicacao-executando.png)

### 2. Página de checkout (/checkout)
![Página de checkout](prints/02-pagina-checkout.png)

### 3. Redirecionamento para login ao acessar recurso protegido sem autenticação (/produtos -> /login)
![Redirecionamento para login](prints/03-redirecionamento-login.png)
