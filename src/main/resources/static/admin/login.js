document.getElementById('loginForm').addEventListener('submit', async e => {
  e.preventDefault();
  const f = e.target, msg = document.getElementById('msg');
  msg.textContent = '';
  const body = new URLSearchParams(new FormData(f));
  try {
    const res = await fetch(f.action, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      body
    });
    if (res.ok) { location.href = '/admin'; return; }
    const data = await res.json().catch(() => ({}));
    msg.textContent = data.error || 'Usuário ou senha inválidos.';
  } catch (err) {
    msg.textContent = 'Não foi possível entrar. Verifique a conexão.';
  }
});
