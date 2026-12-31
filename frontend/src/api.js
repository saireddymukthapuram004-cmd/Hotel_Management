export async function api(path, method = 'GET', body) {
  const token = localStorage.getItem('token');
 const res = await fetch('http://localhost:8081/api' + path, {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token && { Authorization: 'Bearer ' + token }),
    },
    body: body && JSON.stringify(body),
  });
  const text = await res.text();
  let data = text;
  try { data = JSON.parse(text); } catch { /* plain-text response */ }

  if (!res.ok) {
    if (token && (res.status === 401 || res.status === 403)) {
      localStorage.removeItem('token');
      window.location.reload();
    }
    throw new Error(data?.message || `Request failed (${res.status})`);
  }
  return data;
}
