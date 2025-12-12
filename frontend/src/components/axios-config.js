import axios from 'axios';

// Конфигурация по умолчанию
axios.defaults.baseURL = 'http://localhost:8080/backend/api';
axios.defaults.withCredentials = true;
axios.defaults.headers.post['Content-Type'] = 'application/json';

// Интерцептор для обработки ответов
axios.interceptors.response.use(
    response => {
        // Автоматически преобразуем строки в JSON
        if (typeof response.data === 'string') {
            try {
                response.data = JSON.parse(response.data);
            } catch (e) {
                console.warn('Не удалось распарсить ответ как JSON:', response.data);
            }
        }
        return response;
    },
    error => {
        return Promise.reject(error);
    }
);

export default axios;