import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle token expiration
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
};

export const documentAPI = {
  upload: (file, keywords) => {
    const formData = new FormData();
    formData.append('file', file);
    if (keywords) {
      formData.append('keywords', keywords);
    }
    return api.post('/documents/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  getAll: () => api.get('/documents'),
  getAllDocuments: () => api.get('/documents/all'),
  download: (id) => api.get(`/documents/${id}`, { responseType: 'blob' }),
  delete: (id) => api.delete(`/documents/${id}`),
};

export const searchAPI = {
  search: (query) => api.post('/search', { query }),
};

export const adminAPI = {
  getUsers: () => api.get('/admin/users'),
  getDocuments: () => api.get('/admin/documents'),
  getTopKeywords: (limit = 10) => api.get(`/admin/keywords/top?limit=${limit}`),
  getStatistics: () => api.get('/admin/statistics'),
};

export const accessRequestAPI = {
  request: (documentId, message) => api.post('/access-requests/request', { documentId, message }),
  approve: (id) => api.post(`/access-requests/${id}/approve`),
  reject: (id) => api.post(`/access-requests/${id}/reject`),
  getPending: () => api.get('/access-requests/pending'),
  getMyRequests: () => api.get('/access-requests/my-requests'),
};

export default api;
