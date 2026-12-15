# LP2627_E4_C3 — Grupo 4 — Cliente JavaFX

Cliente JavaFX da API REST da Componente 2 (`LP2627_E4_C2`). Este repositório **não** contém o servidor Spring Boot.

## Requisitos
- JDK 21
- Maven (ou Eclipse com suporte Maven)
- API Spring Boot da Componente 2 ativa em `http://localhost:8080`

## Executar
1. Importar no Eclipse: **File > Import > Existing Maven Projects**, selecionar esta pasta.
2. **Project > Maven > Update Project**, se necessário.
3. **Run As > Maven build...**, Goals: `clean javafx:run`.
4. Ou num terminal com Maven instalado: `mvn clean javafx:run`.

O botão **Testar API** verifica `GET /api/reservas`, devolvendo um estado e não bloqueando a interface gráfica.

## Estrutura
- `MainApp`: ponto de entrada e abas para os módulos do grupo;
- `api/ApiClient`: chamadas HTTP e tratamento de erros;
- `api/ApiException`: erros HTTP com código e corpo da resposta;
- `api/ReservaApi`: pedidos à API REST de reservas;
- `dto/ReservaDTO`: leitura das respostas da API;
- `dto/ReservaPedidoDTO`: envio do JSON de criação/edição de reservas.

## Distribuição prevista
- João: menu principal e interface de reservas, US15;
- Pedro: espaços, US11 e US18;
- Gonçalo: equipamentos, US12 e US14;
- Daria: utilizadores e avarias, US16 e US17.

As abas ainda são **estruturas iniciais**, não funcionalidades implementadas.

## GitHub
Criar o repositório `LP2627_E4_C3` no GitHub (vazio), no perfil/organização que a equipa usa; a partir desta pasta:

```bash
git init
git branch -M main
git add .
git commit -m "chore: inicializar cliente JavaFX da componente 3"
git remote add origin https://github.com/OWNER/LP2627_E4_C3.git
git push -u origin main
```

Substituir `OWNER` pelo dono real do repositório. Convidar todos os elementos e os dois docentes. Para cada pessoa, criar uma branch `feature/nome-modulo` antes de alterar código.

## Nota sobre DTOs e validações
Usar DTOs no JavaFX para enviar e receber JSON, não usar entidades JPA no cliente. As validações obrigatórias devem continuar a existir na API (Controller/Service/DTO de entrada) mesmo que sejam retiradas das entidades.
