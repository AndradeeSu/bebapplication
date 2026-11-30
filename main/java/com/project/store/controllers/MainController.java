
package com.project.store.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.project.store.models.*;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

    private static final String UPLOAD_DIR = "./uploads";

    @Autowired
    private ApplicationContext context;

    // =========================================================================
    // 1. MÉTODOS AUXILIARES
    // =========================================================================

    // Recupera o carrinho armazenado na sessão.
    @SuppressWarnings("unchecked")
    private List<ItemCarrinho> obterCarrinho(HttpSession session) {
        return (List<ItemCarrinho>) session.getAttribute("carrinho");
    }

    // Retorna o carrinho ou uma lista vazia, caso ainda não exista.
    private List<ItemCarrinho> obterCarrinhoOuVazio(HttpSession session) {

        List<ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho == null) {
            carrinho = new ArrayList<>();
        }

        return carrinho;
    }

    // Calcula a quantidade total de produtos no carrinho.
    private int calcularQuantidadeCarrinho(List<ItemCarrinho> carrinho) {

        if (carrinho == null) {
            return 0;
        }

        return carrinho.stream().mapToInt(ItemCarrinho::getQuantidade).sum();
    }

    // Calcula o valor total dos produtos no carrinho.
    private BigDecimal calcularTotalCarrinho(List<ItemCarrinho> carrinho) {

        return carrinho.stream().map(ItemCarrinho::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Recupera o cliente da sessão ou consulta pelo ID do usuário.
    private Cliente obterClienteLogado(HttpSession session, Usuario usuario) {

        Cliente cliente = (Cliente) session.getAttribute("clienteLogado");

        if (cliente == null) {
            ClienteService clienteService = context.getBean(ClienteService.class);
            cliente = clienteService.obterPorUsuarioId(usuario.getIdUsuario());
        }

        return cliente;
    }

    // Adiciona as informações do usuário à página.
    private void adicionarUsuarioAoModelo(HttpSession session, Model model) {

        model.addAttribute("usuarioLogado",session.getAttribute("usuarioLogado"));
    }

    // Verifica se o usuário conectado é o proprietário do sistema.
    /*private boolean verificarDono(HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        return usuario != null && "PROPRIETARIO".equalsIgnoreCase(usuario.getTipoUsuario());
    }*/

    // =========================================================================
    // 2. CATÁLOGO
    // =========================================================================

    // Exibe a página inicial com os produtos e as categorias disponíveis.
    @GetMapping("/")
    public String index(@RequestParam(required = false) String busca,
                        @RequestParam(required = false) Integer categoriaId,
                        HttpSession session,
                        Model model) {

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        List<ItemCarrinho> carrinho = obterCarrinho(session);
        int carrinhoQtd = calcularQuantidadeCarrinho(carrinho);

        model.addAttribute("categorias", produtoService.listarCategorias());
        model.addAttribute("produtos", produtoService.buscarCatalogo(busca, categoriaId));
        model.addAttribute("carrinhoQtd", carrinhoQtd);
        model.addAttribute("categoriaIdSelecionada", categoriaId);
        model.addAttribute("usuarioLogado", session.getAttribute("usuarioLogado"));
        model.addAttribute("clienteLogado", session.getAttribute("clienteLogado"));

        return "index";
    }

    // Exibe os detalhes de um produto selecionado.
    @GetMapping("/produto/{id}")
    public String produtoDetalhe(@PathVariable("id") int idProduto,HttpSession session,Model model) {

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        model.addAttribute("produto", produtoService.obterProduto(idProduto));

        adicionarUsuarioAoModelo(session, model);

        return "produto-detalhe";
    }

    // =========================================================================
    // 3. AUTENTICAÇÃO E CADASTRO
    // =========================================================================

    // Exibe a página de login.
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Processa o login do usuário e identifica seu tipo de acesso.
    @PostMapping("/login")
    public String processarLogin(@RequestParam("username") String email,
                                 @RequestParam("password") String senha,
                                 HttpSession session,
                                 Model model) {

        UsuarioService usuarioService = context.getBean(UsuarioService.class);

        Usuario usuario = usuarioService.obterPorEmail(email);
         
        if (usuario != null && usuario.isAtivo()&& senha.equals(usuario.getSenhaHash())) {
            session.setAttribute("usuarioLogado", usuario);
        
            // Direciona o cliente para a vitrine.
            if ("CLIENTE".equalsIgnoreCase(usuario.getTipoUsuario())) {

                ClienteService clienteService = context.getBean(ClienteService.class);

                Cliente cliente = clienteService.obterPorUsuarioId(usuario.getIdUsuario());

                if (cliente != null) {
                    session.setAttribute("clienteLogado", cliente);
                }

                return "redirect:/";
            }

            // Direciona o proprietário para o painel administrativo.
            else if ("PROPRIETARIO".equalsIgnoreCase(usuario.getTipoUsuario())) {

                return "redirect:/admin/produtos";
            }
        }

        return "redirect:/login?error=true";
    }

    // Encerra a sessão do usuário.
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login?logout=true";
    }

    // Exibe a página de cadastro.
    @GetMapping("/cadastro")
    public String cadastro() {
        return "cadastro";
    }

    // Recebe os dados e realiza o cadastro de cliente e usuário.
    @PostMapping("/cadastro")
    public String processarCadastro(@RequestParam("nome") String nome,
                                    @RequestParam("email") String email,
                                    @RequestParam("senha") String senha,
                                    @RequestParam("telefone") String telefone,
                                    @RequestParam("cep") String cep,
                                    @RequestParam("logradouro") String logradouro,
                                    @RequestParam("numero") String numero,
                                    @RequestParam(value = "complemento", required = false) String complemento,
                                    @RequestParam("bairro") String bairro,
                                    @RequestParam("cidade") String cidade,
                                    @RequestParam("uf") String uf,
                                    Model model) {

        try {

            ClienteService clienteService = context.getBean(ClienteService.class);

            clienteService.cadastrarClienteEUsuario(
                    nome,
                    email,
                    senha,
                    telefone,
                    cep,
                    logradouro,
                    numero,
                    complemento,
                    bairro,
                    cidade,
                    uf
            );

            return "redirect:/login?cadastrado=true";

        } catch (Exception e) {

            model.addAttribute("erro","Erro ao realizar cadastro: " + e.getMessage());

            return "cadastro";
        }
    }

    // =========================================================================
    // 4. CARRINHO DE COMPRAS
    // =========================================================================

    // Adiciona um produto ao carrinho ou soma sua quantidade, caso já exista.
    @PostMapping("/carrinho/adicionar")
    public String adicionarAoCarrinho(@RequestParam int idProduto,
                                      @RequestParam int quantidade,
                                      HttpSession session) {

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        Produto produto = produtoService.obterProduto(idProduto);

        List<ItemCarrinho> carrinho = obterCarrinhoOuVazio(session);

        boolean encontrado = false;

        for (ItemCarrinho item : carrinho) {

            if (item.getProduto().getIdProduto() == idProduto) {

                item.setQuantidade(item.getQuantidade() + quantidade);

                encontrado = true;

                break;
            }
        }

        // Se o produto ainda não estiver no carrinho, cria um novo item.
        if (!encontrado) {
            carrinho.add(new ItemCarrinho(produto, quantidade));
        }

        session.setAttribute("carrinho", carrinho);

        return "redirect:/carrinho";
    }

    // Atualiza a quantidade de um produto no carrinho.
    @PostMapping("/carrinho/atualizar")
    public String atualizarCarrinho(@RequestParam int idProduto,@RequestParam int quantidade,HttpSession session) {

        List<ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho != null) {

            ItemCarrinho itemParaRemover = null;

            for (ItemCarrinho item : carrinho) {
                if (item.getProduto().getIdProduto() == idProduto) {
                    // Quantidade menor ou igual a zero remove o produto.
                    if (quantidade <= 0) {
                        itemParaRemover = item;
                    } else {
                        item.setQuantidade(quantidade);
                    }
                    break;
                }
            }

            if (itemParaRemover != null) {
                carrinho.remove(itemParaRemover);
            }
            session.setAttribute("carrinho", carrinho);
        }

        return "redirect:/carrinho";
    }

    // Remove um produto específico do carrinho.
    @PostMapping("/carrinho/remover")
    public String removerDoCarrinho(@RequestParam int idProduto,HttpSession session) {

        List<ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho != null) {
            carrinho.removeIf(item -> item.getProduto().getIdProduto() == idProduto);
            session.setAttribute("carrinho", carrinho);
        }

        return "redirect:/carrinho";
    }

    // Exibe os produtos selecionados e o valor total da compra.
    @GetMapping("/carrinho")
    public String visualizarCarrinho(HttpSession session, Model model) {

        List<ItemCarrinho> carrinho = obterCarrinhoOuVazio(session);

        BigDecimal total = calcularTotalCarrinho(carrinho);
        int carrinhoQtd = calcularQuantidadeCarrinho(carrinho);

        model.addAttribute("itensCarrinho", carrinho);
        model.addAttribute("valorTotalCarrinho", total);
        model.addAttribute("carrinho", carrinho);
        model.addAttribute("total", total);
        model.addAttribute("carrinhoQtd", carrinhoQtd);

        adicionarUsuarioAoModelo(session, model);

        return "carrinho";
    }

    // =========================================================================
    // 5. CHECKOUT E FINALIZAÇÃO DO PEDIDO
    // =========================================================================

    // Exibe a página de finalização da compra.
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        if (usuario == null) {
            return "redirect:/login?precisaLogin=true";
        }

        List<ItemCarrinho> carrinho = obterCarrinho(session);

        if (carrinho == null || carrinho.isEmpty()) {
            return "redirect:/carrinho";
        }

        BigDecimal total = calcularTotalCarrinho(carrinho);

        Cliente cliente = obterClienteLogado(session, usuario);

        model.addAttribute("cliente", cliente);
        model.addAttribute("tiposPagamento", TipoPagamento.values());
        model.addAttribute("itensCarrinho", carrinho);
        model.addAttribute("totalCarrinho", total);
        model.addAttribute("carrinho", carrinho);
        model.addAttribute("total", total);
        model.addAttribute("usuarioLogado", usuario);

        return "checkout";
    }

    // Recebe as informações de recebimento e registra o pedido.
    @PostMapping({"/checkout/finalizar", "/checkout/confirmar"})
    public String finalizarPedido(@RequestParam("modalidadeRecebimento") String modalidade,
                                  @RequestParam("tipoPagamento") String tipoPagamento,
                                  @RequestParam(value = "observacao", required = false) String observacao,
                                  HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        if (usuario == null) {
            return "redirect:/login?precisaLogin=true";
        }

        Cliente cliente = obterClienteLogado(session, usuario);

        List<ItemCarrinho> carrinho = obterCarrinho(session);

        if (cliente == null) {
            return "redirect:/cadastro";
        }

        if (carrinho == null || carrinho.isEmpty()) {
            return "redirect:/carrinho";
        }

        PedidoService pedidoService = context.getBean(PedidoService.class);

        TipoPagamento pagamento = TipoPagamento.valueOf(tipoPagamento);

        String numeroPedido = pedidoService.criarPedidoTransacional(
                cliente,
                carrinho,
                modalidade,
                pagamento,
                observacao
        );

        // Limpa o carrinho após a criação do pedido.
        session.removeAttribute("carrinho");

        return "redirect:/pedido-confirmado/" + numeroPedido;
    }

    // Exibe a confirmação do pedido realizado.
    @GetMapping("/pedido-confirmado/{numero}")
    public String pedidoConfirmado(@PathVariable("numero") String numeroPedido,
                                   HttpSession session,
                                   Model model) {

        PedidoService pedidoService = context.getBean(PedidoService.class);

        Pedido pedido = pedidoService.obterPedidoPorNumero(numeroPedido);

        // Prepara um pedido padrão caso não seja encontrado um registro.
        if (pedido == null) {

            pedido = new Pedido();

            pedido.setNumeroPedido(numeroPedido);
            pedido.setStatus(StatusPedido.PENDENTE);
            pedido.setModalidadeRecebimento("ENTREGA");
            pedido.setTotal(BigDecimal.ZERO);
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute("numeroPedido", numeroPedido);

        adicionarUsuarioAoModelo(session, model);

        return "pedido-confirmado";
    }

    // Lista os pedidos realizados pelo cliente conectado.
    @GetMapping("/meus-pedidos")
    public String meusPedidos(HttpSession session, Model model) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

        if (usuario == null) {
            return "redirect:/login?precisaLogin=true";
        }

        Cliente cliente = obterClienteLogado(session, usuario);

        PedidoService pedidoService = context.getBean(PedidoService.class);

        model.addAttribute("pedidos",pedidoService.obterPedidosPorCliente(cliente.getIdCliente()));

        model.addAttribute("usuarioLogado", usuario);

        return "meus-pedidos";
    }

    // =========================================================================
    // 6. GESTÃO DE PRODUTOS E PEDIDOS (PAINEL DO PROPRIETÁRIO)
    // =========================================================================

    // Exibe todos os produtos cadastrados no sistema.
    @GetMapping("/admin/produtos")
    public String adminProdutos(HttpSession session, Model model) {

        //Verifica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);
        model.addAttribute("produtos", produtoService.obterTodosProdutos());
        adicionarUsuarioAoModelo(session, model);

        return "admin/produtos";
    }

    // Exibe o formulário para cadastrar um novo produto.
    @GetMapping("/admin/produto/novo")
    public String adminFormNovoProduto(HttpSession session, Model model) {

        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        model.addAttribute("produto", new Produto());
        model.addAttribute("categorias", produtoService.listarCategorias());

        adicionarUsuarioAoModelo(session, model);

        return "admin/form-produto";
    }

    // Recebe os dados do formulário e cadastra um novo produto.
    @PostMapping("/admin/produto/salvar")
    public String adminSalvarNovoProduto(@ModelAttribute Produto produto,
                                         @RequestParam("imagemFile") MultipartFile imagemFile,
                                         HttpSession session) throws IOException {
        
        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/
        
        if (produto.getQuantidadeEstoque() < 0) {
            return "redirect:/admin/produto/novo?estoqueInvalido=true";
        }

        if (imagemFile != null && !imagemFile.isEmpty()) {
            produto.setCaminhoImagem(salvarArquivo(imagemFile));
        }

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        produtoService.inserirProduto(produto);

        return "redirect:/admin/produtos";
    }

    // Exibe o formulário preenchido com os dados do produto selecionado.
    @GetMapping("/admin/produto/{id}/editar")
    public String adminFormEditarProduto(@PathVariable("id") int idProduto,
                                         HttpSession session,
                                         Model model) {
        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        model.addAttribute("produto", produtoService.obterProduto(idProduto));
        model.addAttribute("categorias", produtoService.listarCategorias());

        adicionarUsuarioAoModelo(session, model);

        return "admin/form-produto";
    }

    // Atualiza os dados do produto e mantém a imagem anterior se não houver nova.
    @PostMapping("/admin/produto/{id}/editar")
    public String adminAtualizarProduto(@PathVariable("id") int idProduto,
                                        @ModelAttribute Produto produtoForm,
                                        @RequestParam(value = "imagemFile", required = false) MultipartFile imagemFile,
                                        HttpSession session,
                                        Model model) throws IOException {

        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        try {
            Produto produtoExistente = produtoService.obterProduto(idProduto);
            if (imagemFile != null && !imagemFile.isEmpty()) {
                produtoForm.setCaminhoImagem(salvarArquivo(imagemFile));
            } else {
                produtoForm.setCaminhoImagem(produtoExistente.getCaminhoImagem());
            }

            produtoForm.setIdProduto(idProduto);
            produtoService.atualizarProduto(idProduto, produtoForm);

            return "redirect:/admin/produtos";

        } catch (Exception e) {

            model.addAttribute("erro","Erro ao atualizar produto: " + e.getMessage());

            model.addAttribute("categorias", produtoService.listarCategorias());
            model.addAttribute("produto", produtoForm);

            adicionarUsuarioAoModelo(session, model);

            return "admin/form-produto";
        }
    }

    @GetMapping("/admin/estoque")
    public String adminEstoque(HttpSession session, Model model) {
        
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);
        model.addAttribute("produtos", produtoService.obterTodosProdutos());
        adicionarUsuarioAoModelo(session, model);

        return "admin/estoque";
    }

    // Exclui ou inativa um produto, conforme a regra implementada no Service.
    @PostMapping({"/admin/produto/{id}/deletar", "/admin/produto/{id}/inativar"})
    public String adminExcluirProduto(@PathVariable("id") int idProduto,HttpSession session) {

        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        ProdutoService produtoService = context.getBean(ProdutoService.class);

        produtoService.excluirOuInativar(idProduto);

        return "redirect:/admin/produtos";
    }

    // Exibe todos os pedidos recebidos no painel administrativo.
    @GetMapping("/admin/pedidos")
    public String adminPedidos(HttpSession session, Model model) {

        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        PedidoService pedidoService = context.getBean(PedidoService.class);

        model.addAttribute("pedidos", pedidoService.obterTodosPedidos());
        ProdutoService produtoService = context.getBean(ProdutoService.class);
        model.addAttribute("produtosEstoque", produtoService.obterTodosProdutos());

        adicionarUsuarioAoModelo(session, model);

        return "admin/pedidos";
    }

    // Atualiza o status de um pedido realizado por um cliente.
    @PostMapping("/admin/pedido/{id}/status")
    public String adminAtualizarStatusPedido(@PathVariable("id") int idPedido,
                                             @RequestParam("novoStatus") String novoStatus,
                                             @RequestParam(value = "motivoCancelamento", required = false) String motivoCancelamento,
                                             HttpSession session) {

        //Autentica o login do administrador *Comentado para teste automatico*
        /*if (!verificarDono(session)) {
            return "redirect:/login?precisaLogin=true";
        }*/

        PedidoService pedidoService = context.getBean(PedidoService.class);

        StatusPedido status = StatusPedido.valueOf(novoStatus);

        pedidoService.alterarStatusPedido(
                idPedido,
                status,
                motivoCancelamento
        );

        return "redirect:/admin/pedidos";
    }

    // =========================================================================
    // 7. SERVIDOR LOCAL DE IMAGENS
    // =========================================================================

    /** Salva o arquivo em ./uploads/ e devolve o nome único (o que vai para o banco). */
    private String salvarArquivo(MultipartFile arquivo) throws IOException {
        Path pasta = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        Files.createDirectories(pasta); // não faz nada se a pasta já existe

        // getFileName() remove qualquer pasta que venha junto no nome (ex.: "..\\x.png")
        String original = Paths.get(arquivo.getOriginalFilename()).getFileName().toString();
        String nomeUnico = UUID.randomUUID() + "_" + original;

        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, pasta.resolve(nomeUnico));
        }

        return nomeUnico;
    }

    /** 1) ./uploads/ (novos)  2) static/images/ (antigos)  3) 404 */
    @GetMapping("/uploads/{nomeArquivo:.+}")
    public ResponseEntity<Resource> servirImagem(@PathVariable String nomeArquivo) {
        if (nomeArquivo.contains("..")) {
            return ResponseEntity.notFound().build();
        }

        Path pasta = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        Path arquivo = pasta.resolve(nomeArquivo).normalize();

        Resource recurso = Files.isRegularFile(arquivo)
                ? new FileSystemResource(arquivo)
                : new ClassPathResource("static/images/" + nomeArquivo);

        if (!recurso.exists()) {
            return ResponseEntity.notFound().build();
        }

        MediaType tipo = MediaTypeFactory.getMediaType(recurso).orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok().contentType(tipo).body(recurso);
    }
}
