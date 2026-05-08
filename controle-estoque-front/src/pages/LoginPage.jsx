import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api/api";
import "../styles/login.css";

function LoginPage() {
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");

  const navigate = useNavigate();

  function fazerLogin(e) {
  e.preventDefault();
  setErro("");

    if (!email.trim()) {
    setErro("Informe o e-mail.");
    return;
  }

  if (!senha.trim()) {
    setErro("Informe a senha.");
    return;
  }

  const dadosLogin = {
    email,
    senha
  };

 api.post("/auth/login", dadosLogin)
  .then(res => {
    localStorage.setItem("token", res.data.token);
    localStorage.setItem("nome", res.data.nome);
    localStorage.setItem("email", res.data.email);
    localStorage.setItem("perfil", res.data.perfil);

    if (res.data.perfil === "ADMIN") {
      navigate("/dashboard");
    } else {
      navigate("/dashboard");
    }
  })    
    .catch(err => {
      console.error("Erro no login:", err);

      const mensagemErro =
        err.response?.data?.erro ||
        err.response?.data?.message ||
        "Email ou senha inválidos.";

      setErro(mensagemErro);
    });
}

  return (
    <div className="login-container">
      <div className="login-card">
        <h1>Controle de Estoque</h1>
          <h2>Acesse sua conta</h2>

        {erro && <p className="login-erro">{erro}</p>}

        <form onSubmit={fazerLogin}>
          <input
            type="email"
            placeholder="Email"
            value={email}
            onChange={e => setEmail(e.target.value)}
          />

          <input
            type="password"
            placeholder="Senha"
            value={senha}
            onChange={e => setSenha(e.target.value)}
          />

          <button type="submit">Entrar</button>
        </form>
      </div>
    </div>
  );
}

export default LoginPage;