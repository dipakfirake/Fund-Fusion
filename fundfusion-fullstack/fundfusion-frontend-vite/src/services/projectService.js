import api from './api';

const BASE = '/projects';

export function listProjects(){
  return api.get(BASE).then(r=>r.data);
}

export function getProject(id){
  return api.get(`${BASE}/${id}`).then(r=>r.data);
}

export function createProject(payload){
  return api.post(BASE, payload).then(r=>r.data);
}

export function updateProject(id, payload){
  return api.put(`${BASE}/${id}`, payload).then(r=>r.data);
}

export function deleteProject(id){
  return api.delete(`${BASE}/${id}`).then(r=>r.data);
}
