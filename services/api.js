import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8084/api',
  withCredentials: true, // IMPORTANT: required for sending/receiving session cookies
});

export default api;
