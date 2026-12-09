const BASE = import.meta.env.VITE_API_URL ?? "";

export class ApiError extends Error {
  constructor(mensagem, status) {
    super(mensagem);
    this.status = status;
  }
}

export const sessao = {
  ler() {
    try {
      return JSON.parse(sessionStorage.getItem("sessao"));
    } catch {
      return null;
    }
  },
  salvar(dados) {
    sessionStorage.setItem("sessao", JSON.stringify(dados));
  },
  limpar() {
    sessionStorage.removeItem("sessao");
  },
};

export async function api(caminho, { method = "GET", body } = {}) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const atual = sessao.ler();
  if (atual?.token) headers.Authorization = `Bearer ${atual.token}`;

  const res = await fetch(BASE + caminho, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401 && atual?.token) {
    sessao.limpar();
    window.location.assign("/login");
    throw new ApiError("Sessão expirada. Entre novamente.", 401);
  }
  if (!res.ok) {
    let mensagem = "Não foi possível concluir a operação.";
    try {
      mensagem = (await res.json()).mensagem ?? mensagem;
    } catch {
      /* resposta sem corpo JSON */
    }
    throw new ApiError(mensagem, res.status);
  }
  return res.status === 204 ? null : res.json();
}

export const formatarData = (iso) =>
  iso ? new Date(iso).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" }) : "-";
