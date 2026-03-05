import axios from "axios";

export const chatService = axios.create({
  baseURL: import.meta.env.PROD
    ? import.meta.env.VITE_CHAT_BASE_URL
    : "/",
  timeout: 30000,
  responseType: "text"
});

const chatHttp = {
  get(url: string, params?: any, config?: any) {
    return chatService.get(url, { params, ...config });
  },

  post(url: string, data?: any, config?: any) {
    return chatService.post(url, data, config);
  }
};

export default chatHttp;
