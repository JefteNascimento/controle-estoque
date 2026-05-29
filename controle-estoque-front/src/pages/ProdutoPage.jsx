import { useEffect, useState } from "react";
import api from "../api/api";
import "../styles/produto.css";

function ProdutoPage() {
  const [produtos, setProdutos] = useState([]);

  const [paginaAtual, setPaginaAtual] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(0);

  const [editandoId, setEditandoId] = useState(null);

  const [mensagem, setMensagem] = useState("");
  const [tipoMensagem, setTipoMensagem] = useState("");

  const [nome, setNome] = useState("");
  const [descricao, setDescricao] = useState("");
  const [categoria, setCategoria] = useState("");
  const [preco, setPreco] = useState("");
  const [quantidade, setQuantidade] = useState("");

  useEffect(() => {
    buscarProdutos(0);
  }, []);

  function formatarPreco(valor) {
    return new Intl.NumberFormat("pt-BR", {
      style: "currency",
      currency: "BRL"
    }).format(valor);
  }

  function mostrarMensagem(texto, tipo) {
    setMensagem(texto);
    setTipoMensagem(tipo);

    setTimeout(() => {
      setMensagem("");
      setTipoMensagem("");
    }, 3000);
  }

  function handlePrecoChange(e) {
    let valor = e.target.value;

    valor = valor.replace(/\D/g, "");
    valor = Number(valor) / 100;

    setPreco(valor);
  }

  function buscarProdutos(pagina = 0) {
    api.get(`/produtos?page=${pagina}&size=10`)
      .then(response => {
        setProdutos(response.data.content);
        setPaginaAtual(response.data.number);
        setTotalPaginas(response.data.totalPages);
      })
      .catch(error => console.error("Erro ao buscar produtos:", error));
  }

  function limparFormulario() {
    setEditandoId(null);
    setNome("");
    setDescricao("");
    setCategoria("");
    setPreco("");
    setQuantidade("");
  }

  function salvarProduto(event) {
    event.preventDefault();

    if (!nome.trim()) {
      mostrarMensagem("O nome é obrigatório.", "erro");
      return;
    }

    if (!descricao.trim()) {
      mostrarMensagem("A descrição é obrigatória.", "erro");
      return;
    }

    if (!categoria.trim()) {
      mostrarMensagem("A categoria é obrigatória.", "erro");
      return;
    }

    if (!preco || Number(preco) <= 0) {
      mostrarMensagem("O preço deve ser maior que zero.", "erro");
      return;
    }

    if (editandoId === null && (quantidade === "" || Number(quantidade) < 0)) {
      mostrarMensagem("A quantidade não pode ser negativa.", "erro");
      return;
    }

    if (editandoId !== null) {
      const produtoAtualizado = {
        nome: nome.trim(),
        descricao: descricao.trim(),
        categoria: categoria.trim(),
        preco: Number(preco)
      };

      api.put(`/produtos/${editandoId}`, produtoAtualizado)
        .then(() => {
          limparFormulario();
          buscarProdutos(paginaAtual);
          mostrarMensagem("Produto atualizado com sucesso!", "sucesso");
        })
        .catch(error => {
          console.error("Erro ao atualizar produto:", error);
          mostrarMensagem(
            error.response?.data?.erro || "Erro ao atualizar produto.",
            "erro"
          );
        });

      return;
    }

    const novoProduto = {
      nome: nome.trim(),
      descricao: descricao.trim(),
      categoria: categoria.trim(),
      preco: Number(preco),
      quantidade: Number(quantidade)
    };

    api.post("/produtos", novoProduto)
      .then(() => {
        limparFormulario();
        buscarProdutos(0);
        mostrarMensagem("Produto cadastrado com sucesso!", "sucesso");
      })
      .catch(error => {
        console.error("Erro ao cadastrar produto:", error);
        mostrarMensagem(
          error.response?.data?.erro || "Erro ao cadastrar produto.",
          "erro"
        );
      });
  }

  function carregarProdutoParaEditar(produto) {
    setEditandoId(produto.id);
    setNome(produto.nome || "");
    setDescricao(produto.descricao || "");
    setCategoria(produto.categoria || "");
    setPreco(produto.preco || "");
    setQuantidade(produto.quantidade || "");
  }

  function excluirProduto(id) {
    if (!window.confirm("Tem certeza que deseja excluir?")) return;

    api.delete(`/produtos/${id}`)
      .then(() => {
        buscarProdutos(paginaAtual);
        mostrarMensagem("Produto excluído com sucesso!", "sucesso");
      })
      .catch(error => {
        console.error("Erro ao excluir produto:", error);
        mostrarMensagem(
          error.response?.data?.erro || "Erro ao excluir produto.",
          "erro"
        );
      });
  }

  function paginaAnterior() {
    if (paginaAtual > 0) {
      buscarProdutos(paginaAtual - 1);
    }
  }

  function proximaPagina() {
    if (paginaAtual < totalPaginas - 1) {
      buscarProdutos(paginaAtual + 1);
    }
  }

  return (
    <div className="page-container">
      {mensagem && (
        <div className={`mensagem ${tipoMensagem}`}>
          {mensagem}
        </div>
      )}

      <div className="card">
        <h2>{editandoId !== null ? "Editar produto" : "Cadastrar produto"}</h2>

        <form onSubmit={salvarProduto}>
          <input
            type="text"
            placeholder="Nome do produto"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
          />

          <input
            type="text"
            placeholder="Descrição"
            value={descricao}
            onChange={(e) => setDescricao(e.target.value)}
          />

          <input
            type="text"
            placeholder="Categoria"
            value={categoria}
            onChange={(e) => setCategoria(e.target.value)}
          />

          <input
            type="text"
            placeholder="Preço"
            value={preco ? formatarPreco(preco) : ""}
            onChange={handlePrecoChange}
          />

          <input
            type="number"
            placeholder="Quantidade"
            value={quantidade}
            onChange={(e) => setQuantidade(e.target.value)}
            disabled={editandoId !== null}
          />

          <button type="submit">
            {editandoId !== null ? "Atualizar" : "Salvar"}
          </button>

          {editandoId !== null && (
            <button type="button" className="btn-cancelar" onClick={limparFormulario}>
              Cancelar
            </button>
          )}
        </form>
      </div>

      <div className="card">
        <h2>Produtos cadastrados</h2>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nome</th>
              <th>Descrição</th>
              <th>Categoria</th>
              <th>Preço</th>
              <th>Quantidade</th>
              <th>Ações</th>
            </tr>
          </thead>

          <tbody>
            {produtos.map(produto => (
              <tr key={produto.id}>
                <td>{produto.id}</td>
                <td>{produto.nome}</td>
                <td>{produto.descricao}</td>
                <td>{produto.categoria}</td>
                <td>{formatarPreco(produto.preco)}</td>
                <td>{produto.quantidade}</td>
                <td className="acoes">
                  <button className="btn-editar" onClick={() => carregarProdutoParaEditar(produto)}>
                    Editar
                  </button>

                  <button className="btn-excluir" onClick={() => excluirProduto(produto.id)}>
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        <div className="paginacao">
          <button onClick={paginaAnterior} disabled={paginaAtual === 0}>
            Anterior
          </button>

          <span>
            Página {paginaAtual + 1} de {totalPaginas}
          </span>

          <button onClick={proximaPagina} disabled={paginaAtual >= totalPaginas - 1}>
            Próxima
          </button>
        </div>
      </div>
    </div>
  );
}

export default ProdutoPage;