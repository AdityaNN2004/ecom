import axios from 'axios';

const axiosClient = axios.create({
    // 1. Added /api to the end of the URL
    baseURL: 'https://ecom-production-9f89a177.up.railway.app/api',
    headers: {
        'Content-Type': 'application/json',
    },
});

// Request Interceptor: Automatically attach the JWT token to every request if it exists
axiosClient.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// Response Interceptor: If the backend returns 401, log the user out
axiosClient.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response && error.response.status === 401) {
            // 2. Check if the user is trying to login or register. 
            // If they are, don't force a redirect. Let the page show the error toast.
            const isAuthUrl = error.config.url.includes('/auth/login') || error.config.url.includes('/auth/register');

            if (!isAuthUrl) {
                localStorage.removeItem('token');
                if (window.location.pathname !== '/login') {
                    window.location.href = '/login';
                }
            }
        }
        return Promise.reject(error);
    }
);

export default axiosClient;