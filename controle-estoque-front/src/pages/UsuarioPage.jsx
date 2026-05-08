import { useEffect, useState } from "react";
import api from "../api/api";
import "../styles/usuario.css";

function UsuarioPage() {
  const [usuarios, setUsuarios] = useState([]);

  const [editandoId, setEditandoId] = useState(null);

  const [nome, setNome] = useState("");
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [perfil, setPerfil] = useState("OPERADOR");

  const [mensagem, setMensagem] = useState("");
  const [tipoMensagem, setTipoMensagem] = useState("");

  useEffect(() => {
    buscarUsuarios();
  }, []);

  function buscarUsuarios() {
    api.get("/usuarios")
      .then(res => setUsuarios(res.data))
      .catch(err => console.error("Erro ao buscar usuários:", err));
  }

  function mostrarMensagem(texto, tipo) {
    setMensagem(texto);
    setTipoMensagem(tipo);

    setTimeout(() => {
      setMensagem("");
      setTipoMensagem("");
    }, 3000);
  }

  function limparFormulario() {
    setEditandoId(null);
    setNome("");
    setEmail("");
    setSenha("");
    setPerfil("OPERADOR");
  }

  function salvarUsuario(e) {
    e.preventDefault();

    if (!nome.trim()) {
      mostrarMensagem("O nome é obrigatório.", "erro");
      return;
    }

    if (!email.trim()) {
      mostrarMensagem("O email é obrigatório.", "erro");
      return;
    }

    if (!editandoId && !senha.trim()) {
      mostrarMensagem("A senha é obrigatória no cadastro.", "erro");
      return;
    }

    const usuario = {
      nome: nome.trim(),
      email: email.trim(),
      perfil: perfil
    };

    if (senha.trim()) {
      usuario.senha = senha.trim();
    }

    if (editandoId !== null) {
      console.log("Editando ID:", editandoId);
      console.log("Usuário enviado:", usuario);

      api.put(`/usuarios/${editandoId}`, usuario)
  .then((res) => {
    console.log("Resposta do PUT:", res.data);

    limparFormulario();
    buscarUsuarios();
    mostrarMensagem("Usuário atualizado com sucesso!", "sucesso");
  })
  .catch(err => {
    console.error("Status:", err.response?.status);
    console.error("Resposta do back:", err.response?.data);
    console.error("Erro completo:", err);
  });

      return;
    }

    api.post("/usuarios", usuario)
      .then(() => {
        limparFormulario();
        buscarUsuarios();
        mostrarMensagem("Usuário cadastrado com sucesso!", "sucesso");
      })
      .catch(err => {
        console.error("Erro ao cadastrar usuário:", err);
        mostrarMensagem(
          err.response?.data?.erro || "Erro ao cadastrar usuário.",
          "erro"
        );
      });
  }

  function editar(usuario) {
    setEditandoId(usuario.id);
    setNome(usuario.nome || "");
    setEmail(usuario.email || "");
    setPerfil(usuario.perfil || "OPERADOR");
    setSenha("");
  }

  function excluir(id) {
    if (!window.confirm("Tem certeza que deseja excluir este usuário?")) return;

    api.delete(`/usuarios/${id}`)
      .then(() => {
        buscarUsuarios();
        mostrarMensagem("Usuário excluído com sucesso!", "sucesso");
      })
      .catch(err => {
        console.error("Erro ao excluir usuário:", err);
        mostrarMensagem(
          err.response?.data?.erro || "Erro ao excluir usuário.",
          "erro"
        );
      });
  }

  return (
    <div className="container">      

      {mensagem && (
        <div className={`mensagem ${tipoMensagem}`}>
          {mensagem}
        </div>
      )}

      <div className="card">
        <h2>{editandoId !== null ? "Editar usuário" : "Cadastrar usuário"}</h2>

        <form onSubmit={salvarUsuario}>
          <input
            type="text"
            placeholder="Nome"
            value={nome}
            onChange={(e) => setNome(e.target.value)}
          />

          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          {editandoId !== null ? (
            <input
              type="password"
              placeholder="Nova senha (opcional)"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
            />
          ) : (
            <input
              type="password"
              placeholder="Senha"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
            />
          )}

          <select
            value={perfil}
            onChange={(e) => setPerfil(e.target.value)}
          >
            <option value="ADMIN">ADMIN</option>
            <option value="OPERADOR">OPERADOR</option>
          </select>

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
        <h2>Lista de usuários</h2>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Nome</th>
              <th>Email</th>
              <th>Perfil</th>
              <th>Ações</th>
            </tr>
          </thead>

          <tbody>
            {usuarios.map(usuario => (
              <tr key={usuario.id}>
                <td>{usuario.id}</td>
                <td>{usuario.nome}</td>
                <td>{usuario.email}</td>
                <td>{usuario.perfil}</td>

                <td className="acoes">
                  <button type="button" className="btn-editar" onClick={() => editar(usuario)}>
                    Editar
                  </button>

                  <button type="button" className="btn-excluir" onClick={() => excluir(usuario.id)}>
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default UsuarioPage;