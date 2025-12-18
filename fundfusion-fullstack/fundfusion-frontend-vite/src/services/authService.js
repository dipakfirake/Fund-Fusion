import api from './api';

const AUTH_URL = '/auth';

export async function login(email, password){
  const res = await api.post(`${AUTH_URL}/login`, { email, password });
  if(res.data && res.data.token){
    const token = res.data.token;
    localStorage.setItem('ff_token', token);
    try{
      const me = await api.get(`${AUTH_URL}/me`);
      if(me && me.data){
        localStorage.setItem('ff_user', JSON.stringify(me.data));
      }
    }catch(e){
      try{ const payload = JSON.parse(atob(token.split('.')[1])); localStorage.setItem('ff_user', JSON.stringify({ email: payload.sub })); }catch(__){ localStorage.setItem('ff_user', JSON.stringify({})); }
    }
  }
  return res.data;
}

export async function register(name, email, password){
  const res = await api.post(`${AUTH_URL}/register`, { name, email, password });
  return res.data;
}

export function logout(){
  localStorage.removeItem('ff_token');
  localStorage.removeItem('ff_user');
}

export function getCurrentUser(){
  try{ return JSON.parse(localStorage.getItem('ff_user')); }catch(e){ return null; }
}
