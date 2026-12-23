/* Small wrapper around fetch(). Every page uses these helpers to talk to the Spring Boot REST API. */
class ApiError extends Error {
  constructor(message, fieldErrors, status) {
    super(message);
    this.fieldErrors = fieldErrors || null;
    this.status = status;
  }
}

async function api(path, method = 'GET', body = null) {
  const options = { method, credentials: 'same-origin', headers: { 'Accept': 'application/json' } };
  if (body !== null) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }
  const res = await fetch(path, options);
  if (res.status === 401) {                       // session expired or not logged in
    window.location.href = '/login.html';
    throw new ApiError('Please log in again', null, 401);
  }
  if (res.status === 204) return null;
  let data = null;
  try { data = await res.json(); } catch (e) { /* empty body */ }
  if (!res.ok) {
    throw new ApiError((data && data.message) || 'Request failed (' + res.status + ')', data && data.fieldErrors, res.status);
  }
  return data;
}

const apiGet = (path) => api(path);
const apiPost = (path, body) => api(path, 'POST', body);
const apiPut = (path, body) => api(path, 'PUT', body);
const apiPatch = (path, body) => api(path, 'PATCH', body);
const apiDelete = (path) => api(path, 'DELETE');
