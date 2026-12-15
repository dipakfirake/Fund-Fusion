import axios from 'axios';

const API_BASE = (import.meta.env.VITE_API_URL || 'http://localhost:8081') + '/api/investments';

const investmentService = {
  getUserDashboard: (token) => {
    return axios.get(`${API_BASE}/dashboard`, { headers: { 'Authorization': `Bearer ${token}` } });
  },
  getInvestmentPlans: (token) => {
    const headers = token ? { 'Authorization': `Bearer ${token}` } : {};
    return axios.get(`${API_BASE}/plans`, { headers });
  },
  createInvestment: (a, b) => {
    let data, token;
    if (typeof a === 'string' && b) { token = a; data = b; } else { data = a; token = b; }
    const headers = token ? { 'Authorization': `Bearer ${token}` } : {};
    return axios.post(`${API_BASE}/invest`, data, { headers });
  },
  getMyInvestments: (token) => { return axios.get(`${API_BASE}/my-investments`, { headers: { 'Authorization': `Bearer ${token}` } }); },
  getProjectInvestments: (projectId, token) => { return axios.get(`${API_BASE}/project/${projectId}`, { headers: { 'Authorization': `Bearer ${token}` } }); },
  createInvestmentPlan: (data, token) => { return axios.post(`${API_BASE}/plans`, data, { headers: { 'Authorization': `Bearer ${token}` } }); },
  calculateReturns: (principal, rate, years) => { return principal * Math.pow(1 + rate / 100, years); }
};

export default investmentService;
